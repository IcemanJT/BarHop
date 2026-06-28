package com.barhop.backend.bar;

import com.barhop.backend.AbstractIntegrationTest;
import com.barhop.backend.auth.AuthPrincipal;
import com.barhop.backend.bar.dto.BarResponse;
import com.barhop.backend.bar.dto.CreateBarRequest;
import com.barhop.backend.bar.dto.UpdateBarRequest;
import com.barhop.backend.user.UserRole;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Transactional
class BarIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private BarService barService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void create_persistsBarLinkedToCreatingOwner() {
        // given
        AuthPrincipal owner = insertOwner();
        CreateBarRequest request = new CreateBarRequest(
                "Nowy Bar", "Opis", "ul. Testowa 1",
                new BigDecimal("50.060000"), new BigDecimal("19.940000"),
                LocalTime.of(18, 0), LocalTime.of(2, 0));

        // when
        BarResponse created = barService.create(request, owner);

        // then
        BarResponse reloaded = barService.findById(created.id());
        assertThat(reloaded.name()).isEqualTo("Nowy Bar");
        assertThat(reloaded.address()).isEqualTo("ul. Testowa 1");
        assertThat(reloaded.ownerId()).isEqualTo(owner.id());
    }

    @Test
    void create_throws403_forRegularUser() {
        // given
        AuthPrincipal user = insertUserPrincipal(UserRole.USER);
        CreateBarRequest request = new CreateBarRequest(
                "Nielegalny Bar", null, "ul. Zakazana 1",
                new BigDecimal("50.0"), new BigDecimal("19.9"), null, null);

        // when / then
        long before = countBars();
        assertThatThrownBy(() -> barService.create(request, user))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Only bar owners and admins");
        assertThat(countBars()).isEqualTo(before);
    }

    @Test
    void findNearby_returnsBarsWithinRadiusOrderedByDistance() {
        // given
        AuthPrincipal owner = insertOwner();
        barService.create(new CreateBarRequest(
                "Bar Dalszy", null, "ul. Dalsza 1",
                new BigDecimal("52.050000"), new BigDecimal("21.000000"), null, null), owner);
        barService.create(new CreateBarRequest(
                "Bar Bliższy", null, "ul. Bliska 1",
                new BigDecimal("52.010000"), new BigDecimal("21.000000"), null, null), owner);

        // when
        List<BarResponse> result = barService.findNearby(52.0, 21.0, 10.0);

        // then
        assertThat(result).extracting(BarResponse::name)
                .containsExactly("Bar Bliższy", "Bar Dalszy");
    }

    @Test
    void findManagedBy_returnsOnlyBarsOwnedByThatOwner() {
        // given
        AuthPrincipal ownerA = insertOwner();
        AuthPrincipal ownerB = insertOwner();
        barService.create(new CreateBarRequest(
                "A1", null, "ul. A 1", null, null, null, null), ownerA);
        barService.create(new CreateBarRequest(
                "A2", null, "ul. A 2", null, null, null, null), ownerA);
        barService.create(new CreateBarRequest(
                "B1", null, "ul. B 1", null, null, null, null), ownerB);

        // when
        List<BarResponse> managed = barService.findManagedBy(ownerA);

        // then
        assertThat(managed).extracting(BarResponse::name).containsExactlyInAnyOrder("A1", "A2");
        assertThat(managed).allMatch(b -> b.ownerId().equals(ownerA.id()));
    }

    @Test
    void update_persistsChangedFields() {
        // given
        AuthPrincipal owner = insertOwner();
        BarResponse created = barService.create(new CreateBarRequest(
                "Stary Bar", "Stary opis", "ul. Stara 1",
                new BigDecimal("50.0"), new BigDecimal("19.9"),
                LocalTime.of(18, 0), LocalTime.of(2, 0)), owner);

        // when
        barService.update(created.id(), new UpdateBarRequest(
                "Nowy Bar", "Nowy opis", "ul. Nowa 5",
                new BigDecimal("50.07"), new BigDecimal("19.95"),
                LocalTime.of(20, 0), LocalTime.of(4, 0)), owner);

        // then
        BarResponse reloaded = barService.findById(created.id());
        assertThat(reloaded.name()).isEqualTo("Nowy Bar");
        assertThat(reloaded.address()).isEqualTo("ul. Nowa 5");
        assertThat(reloaded.opensAt()).isEqualTo(LocalTime.of(20, 0));
    }

    @Test
    void delete_removesBarFromDatabase() {
        // given
        AuthPrincipal owner = insertOwner();
        BarResponse created = barService.create(new CreateBarRequest(
                "Do usunięcia", null, "ul. Krótka 1", null, null, null, null), owner);

        // when
        barService.delete(created.id(), owner);

        // then
        assertThatThrownBy(() -> barService.findById(created.id()))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining(String.valueOf(created.id()));
    }

    private AuthPrincipal insertOwner() {
        return insertUserPrincipal(UserRole.BAR_OWNER);
    }

    private AuthPrincipal insertUserPrincipal(UserRole role) {
        String email = "it-bar-" + UUID.randomUUID() + "@example.com";
        Long userId = jdbcTemplate.queryForObject(
                """
                INSERT INTO users (email, password_hash, display_name, role)
                VALUES (?, ?, ?, ?)
                RETURNING id
                """,
                Long.class,
                email, "test-hash", "Integration Owner", role.name()
        );
        return new AuthPrincipal(userId, email, "Integration Owner", role);
    }

    private long countBars() {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM bars", Long.class);
    }
}

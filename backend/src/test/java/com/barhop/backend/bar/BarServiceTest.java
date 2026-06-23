package com.barhop.backend.bar;

import com.barhop.backend.auth.AuthPrincipal;
import com.barhop.backend.bar.dto.BarResponse;
import com.barhop.backend.bar.dto.CreateBarRequest;
import com.barhop.backend.bar.dto.UpdateBarRequest;
import com.barhop.backend.user.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BarServiceTest {

    @Mock
    private BarRepository barRepository;

    @InjectMocks
    private BarService barService;

    private Bar bar;
    private AuthPrincipal barOwner;
    private AuthPrincipal admin;

    @BeforeEach
    void setUp() {
        bar = new Bar();
        bar.setId(1L);
        bar.setName("Demo Bar");
        bar.setAddress("Rynek Główny 1, Kraków");
        bar.setLatitude(new BigDecimal("50.061430"));
        bar.setLongitude(new BigDecimal("19.936580"));
        bar.setOwnerId(2L);
        bar.setCreatedAt(LocalDateTime.now());

        barOwner = new AuthPrincipal(2L, "owner@example.com", "Owner", UserRole.BAR_OWNER);
        admin = new AuthPrincipal(3L, "admin@example.com", "Admin", UserRole.ADMIN);
    }

    @Test
    void findAll_returnsMappedResponses() {
        when(barRepository.findAll()).thenReturn(List.of(bar));

        List<BarResponse> result = barService.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).id()).isEqualTo(1L);
        assertThat(result.get(0).name()).isEqualTo("Demo Bar");
    }

    @Test
    void findAll_returnsEmptyList_whenNoBars() {
        when(barRepository.findAll()).thenReturn(List.of());

        assertThat(barService.findAll()).isEmpty();
    }

    @Test
    void findById_returnsResponse_whenBarExists() {
        when(barRepository.findById(1L)).thenReturn(Optional.of(bar));

        BarResponse response = barService.findById(1L);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("Demo Bar");
        assertThat(response.address()).isEqualTo("Rynek Główny 1, Kraków");
    }

    @Test
    void findById_throws404_whenBarNotFound() {
        when(barRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> barService.findById(99L))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("99");
    }

    @Test
    void create_savesBarWithAuthenticatedOwner() {
        CreateBarRequest req = new CreateBarRequest(
                "Nowy Bar", "Opis", "ul. Testowa 1",
            new BigDecimal("50.06"), new BigDecimal("19.94"),
            LocalTime.of(18, 0), LocalTime.of(2, 0));

        when(barRepository.save(any(Bar.class))).thenReturn(bar);

        barService.create(req, barOwner);

        ArgumentCaptor<Bar> captor = ArgumentCaptor.forClass(Bar.class);
        verify(barRepository).save(captor.capture());
        assertThat(captor.getValue().getOwnerId()).isEqualTo(2L);
        assertThat(captor.getValue().getName()).isEqualTo("Nowy Bar");
    }

    @Test
    void create_allowsAdminAndSetsOwnerToAdmin() {
        CreateBarRequest req = new CreateBarRequest(
                "Admin Bar", null, "ul. Admin 1",
            new BigDecimal("50.06"), new BigDecimal("19.94"), null, null);

        when(barRepository.save(any(Bar.class))).thenReturn(bar);

        barService.create(req, admin);

        ArgumentCaptor<Bar> captor = ArgumentCaptor.forClass(Bar.class);
        verify(barRepository).save(captor.capture());
        assertThat(captor.getValue().getOwnerId()).isEqualTo(3L);
    }

    @Test
    void create_throws403_forRegularUser() {
        CreateBarRequest req = new CreateBarRequest(
                "Nowy Bar", null, "ul. Testowa 1",
            new BigDecimal("50.06"), new BigDecimal("19.94"), null, null);
        AuthPrincipal user = new AuthPrincipal(4L, "user@example.com", "User", UserRole.USER);

        assertThatThrownBy(() -> barService.create(req, user))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Only bar owners and admins may create bars");

        verify(barRepository, never()).save(any());
    }

    @Test
    void update_updatesFieldsAndReturnsResponse() {
        UpdateBarRequest req = new UpdateBarRequest(
                "Zaktualizowany Bar", "Nowy opis", "ul. Nowa 5",
            new BigDecimal("50.07"), new BigDecimal("19.95"),
            LocalTime.of(20, 0), LocalTime.of(4, 0));

        when(barRepository.findById(1L)).thenReturn(Optional.of(bar));
        when(barRepository.save(bar)).thenReturn(bar);

        barService.update(1L, req, barOwner);

        assertThat(bar.getName()).isEqualTo("Zaktualizowany Bar");
        assertThat(bar.getAddress()).isEqualTo("ul. Nowa 5");
        assertThat(bar.getOpensAt()).isEqualTo(LocalTime.of(20, 0));
        assertThat(bar.getClosesAt()).isEqualTo(LocalTime.of(4, 0));
        verify(barRepository).save(bar);
    }

    @Test
    void update_throws403_whenUserIsNotOwnerOrAdmin() {
        UpdateBarRequest req = new UpdateBarRequest(
            "X", null, "X", null, null, null, null);
        AuthPrincipal stranger = new AuthPrincipal(5L, "other@example.com", "Other", UserRole.BAR_OWNER);

        when(barRepository.findById(1L)).thenReturn(Optional.of(bar));

        assertThatThrownBy(() -> barService.update(1L, req, stranger))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Only the bar owner or admin");
    }

    @Test
    void update_throws404_whenBarNotFound() {
        UpdateBarRequest req = new UpdateBarRequest(
            "X", null, "X", null, null, null, null);

        when(barRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> barService.update(99L, req, barOwner))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("99");
    }

    @Test
    void delete_callsDeleteById_whenOwnerMatches() {
        when(barRepository.findById(1L)).thenReturn(Optional.of(bar));

        barService.delete(1L, barOwner);

        verify(barRepository).deleteById(1L);
    }

    @Test
    void delete_throws404_whenBarNotFound() {
        when(barRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> barService.delete(99L, barOwner))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("99");

        verify(barRepository, never()).deleteById(any());
    }

    @Test
    void findManagedBy_returnsOwnedBars_forBarOwner() {
        when(barRepository.findByOwnerId(2L)).thenReturn(List.of(bar));

        List<BarResponse> result = barService.findManagedBy(barOwner);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).ownerId()).isEqualTo(2L);
        verify(barRepository).findByOwnerId(2L);
        verify(barRepository, never()).findAll();
    }

    @Test
    void findManagedBy_returnsAllBars_forAdmin() {
        when(barRepository.findAll()).thenReturn(List.of(bar));

        List<BarResponse> result = barService.findManagedBy(admin);

        assertThat(result).hasSize(1);
        verify(barRepository).findAll();
        verify(barRepository, never()).findByOwnerId(any());
    }

    @Test
    void findManagedBy_throws403_forRegularUser() {
        AuthPrincipal user = new AuthPrincipal(4L, "user@example.com", "User", UserRole.USER);

        assertThatThrownBy(() -> barService.findManagedBy(user))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Only bar owners and admins may create bars");
    }

    @Test
    void findNearby_returnsBarWithinRadius() {
        Bar nearBar = new Bar();
        nearBar.setId(1L);
        nearBar.setName("Bar Blisko");
        nearBar.setAddress("Test");
        nearBar.setLatitude(new BigDecimal("50.010000"));
        nearBar.setLongitude(new BigDecimal("20.000000"));
        nearBar.setCreatedAt(LocalDateTime.now());

        when(barRepository.findAllWithCoordinates()).thenReturn(List.of(nearBar));

        List<BarResponse> result = barService.findNearby(50.0, 20.0, 5.0);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).name()).isEqualTo("Bar Blisko");
    }

    @Test
    void findNearby_excludesBarOutsideRadius() {
        Bar farBar = new Bar();
        farBar.setId(2L);
        farBar.setName("Bar Daleko");
        farBar.setAddress("Test");
        farBar.setLatitude(new BigDecimal("52.229700"));
        farBar.setLongitude(new BigDecimal("21.012200"));
        farBar.setCreatedAt(LocalDateTime.now());

        when(barRepository.findAllWithCoordinates()).thenReturn(List.of(farBar));

        List<BarResponse> result = barService.findNearby(50.0614, 19.9366, 5.0);

        assertThat(result).isEmpty();
    }

    @Test
    void findNearby_sortsByDistanceAscending() {
        Bar barA = new Bar();
        barA.setId(1L); barA.setName("Dalszy");
        barA.setAddress("X");
        barA.setLatitude(new BigDecimal("50.030000"));
        barA.setLongitude(new BigDecimal("20.000000"));
        barA.setCreatedAt(LocalDateTime.now());

        Bar barB = new Bar();
        barB.setId(2L); barB.setName("Bliższy");
        barB.setAddress("X");
        barB.setLatitude(new BigDecimal("50.010000"));
        barB.setLongitude(new BigDecimal("20.000000"));
        barB.setCreatedAt(LocalDateTime.now());

        when(barRepository.findAllWithCoordinates()).thenReturn(List.of(barA, barB));

        List<BarResponse> result = barService.findNearby(50.0, 20.0, 10.0);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).name()).isEqualTo("Bliższy");
        assertThat(result.get(1).name()).isEqualTo("Dalszy");
    }
}

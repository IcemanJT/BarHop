package com.barhop.backend.bar;

import com.barhop.backend.auth.AuthPrincipal;
import com.barhop.backend.bar.dto.BarResponse;
import com.barhop.backend.bar.dto.CreateBarRequest;
import com.barhop.backend.bar.dto.UpdateBarRequest;
import com.barhop.backend.user.UserRole;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class BarControllerTest {

    @Mock
    private BarService barService;

    @InjectMocks
    private BarController barController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    private BarResponse sampleResponse;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper()
                .findAndRegisterModules()
                .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);

        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(barController)
                .setValidator(validator)
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .build();

        sampleResponse = new BarResponse(
                1L,
                "Demo Bar",
                "Example bar for development",
                "Krakow, Rynek Glowny 1",
                new BigDecimal("50.061430"),
                new BigDecimal("19.936580"),
            LocalTime.of(12, 0),
            LocalTime.of(2, 0),
                2L,
                LocalDateTime.now()
        );
    }

    private RequestPostProcessor asBarOwner() {
        return request -> {
            AuthPrincipal principal = new AuthPrincipal(2L, "owner@example.com", "Owner", UserRole.BAR_OWNER);
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(principal, null)
            );
            return request;
        };
    }

    @Test
    void getAll_returns200WithBarList() throws Exception {
        when(barService.findAll()).thenReturn(List.of(sampleResponse));

        mockMvc.perform(get("/api/bars"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Demo Bar"))
                .andExpect(jsonPath("$[0].address").value("Krakow, Rynek Glowny 1"));
    }

    @Test
    void getAll_returns200WithEmptyList_whenNoBars() throws Exception {
        when(barService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/bars"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void getManaged_returns200WithOwnedBars_forBarOwner() throws Exception {
        when(barService.findManagedBy(any(AuthPrincipal.class))).thenReturn(List.of(sampleResponse));

        mockMvc.perform(get("/api/bars/mine").with(asBarOwner()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].ownerId").value(2));
    }

    @Test
    void getById_returns200WithDetails_whenFound() throws Exception {
        when(barService.findById(1L)).thenReturn(sampleResponse);

        mockMvc.perform(get("/api/bars/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Demo Bar"))
                .andExpect(jsonPath("$.ownerId").value(2))
            .andExpect(jsonPath("$.opensAt").value("12:00:00"))
            .andExpect(jsonPath("$.closesAt").value("02:00:00"));
    }

    @Test
    void getById_returns404_whenNotFound() throws Exception {
        when(barService.findById(99L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Bar not found with id: 99"));

        mockMvc.perform(get("/api/bars/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getNearby_returns200WithBarsWithinRadius() throws Exception {
        when(barService.findNearby(50.0614, 19.9366, 5.0)).thenReturn(List.of(sampleResponse));

        mockMvc.perform(get("/api/bars/nearby")
                        .param("lat", "50.0614")
                        .param("lng", "19.9366")
                        .param("radius", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Demo Bar"));

        verify(barService).findNearby(50.0614, 19.9366, 5.0);
    }

    @Test
    void getNearby_usesDefaultRadius_whenNotProvided() throws Exception {
        when(barService.findNearby(50.0, 20.0, 5.0)).thenReturn(List.of());

        mockMvc.perform(get("/api/bars/nearby")
                        .param("lat", "50.0")
                        .param("lng", "20.0"))
                .andExpect(status().isOk());

        verify(barService).findNearby(50.0, 20.0, 5.0);
    }

    @Test
    void create_returns201WithLocationHeader_whenValid() throws Exception {
        CreateBarRequest request = new CreateBarRequest(
                "Nowy Bar", "Opis", "ul. Testowa 1",
            new BigDecimal("50.06"), new BigDecimal("19.94"),
            LocalTime.of(18, 0), LocalTime.of(2, 0));

        when(barService.create(any(CreateBarRequest.class), any(AuthPrincipal.class))).thenReturn(sampleResponse);

        mockMvc.perform(post("/api/bars")
                        .with(asBarOwner())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/bars/1")))
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void create_returns400_whenNameIsBlank() throws Exception {
        CreateBarRequest invalid = new CreateBarRequest(
                "", "Opis", "ul. Testowa 1",
            new BigDecimal("50.06"), new BigDecimal("19.94"),
            LocalTime.of(18, 0), LocalTime.of(2, 0));

        mockMvc.perform(post("/api/bars")
                        .with(asBarOwner())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());

        verify(barService, never()).create(any(), any());
    }

    @Test
    void update_returns200WithUpdatedBar_whenValid() throws Exception {
        UpdateBarRequest request = new UpdateBarRequest(
                "Zaktualizowany Bar", "Nowy opis", "ul. Nowa 5",
            new BigDecimal("50.07"), new BigDecimal("19.95"),
            LocalTime.of(20, 0), LocalTime.of(4, 0));
        BarResponse updated = new BarResponse(
                1L, "Zaktualizowany Bar", "Nowy opis", "ul. Nowa 5",
            new BigDecimal("50.07"), new BigDecimal("19.95"),
            LocalTime.of(20, 0), LocalTime.of(4, 0),
                2L, LocalDateTime.now());

        when(barService.update(eq(1L), any(UpdateBarRequest.class), any(AuthPrincipal.class))).thenReturn(updated);

        mockMvc.perform(put("/api/bars/1")
                        .with(asBarOwner())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Zaktualizowany Bar"))
            .andExpect(jsonPath("$.opensAt").value("20:00:00"))
            .andExpect(jsonPath("$.closesAt").value("04:00:00"));
    }

    @Test
    void update_returns400_whenAddressIsBlank() throws Exception {
        UpdateBarRequest invalid = new UpdateBarRequest(
                "Bar", "Opis", "",
            new BigDecimal("50.07"), new BigDecimal("19.95"),
            LocalTime.of(20, 0), LocalTime.of(4, 0));

        mockMvc.perform(put("/api/bars/1")
                        .with(asBarOwner())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());

        verify(barService, never()).update(any(), any(), any());
    }

    @Test
    void update_returns404_whenBarNotFound() throws Exception {
        UpdateBarRequest request = new UpdateBarRequest(
                "Bar", "Opis", "ul. Nowa 5",
            new BigDecimal("50.07"), new BigDecimal("19.95"),
            LocalTime.of(20, 0), LocalTime.of(4, 0));

        when(barService.update(eq(99L), any(), any(AuthPrincipal.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Bar not found with id: 99"));

        mockMvc.perform(put("/api/bars/99")
                        .with(asBarOwner())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void delete_returns204NoContent_whenDeleted() throws Exception {
        doNothing().when(barService).delete(eq(1L), any(AuthPrincipal.class));

        mockMvc.perform(delete("/api/bars/1").with(asBarOwner()))
                .andExpect(status().isNoContent());

        verify(barService).delete(eq(1L), any(AuthPrincipal.class));
    }

    @Test
    void delete_returns404_whenBarNotFound() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Bar not found with id: 99"))
                .when(barService).delete(eq(99L), any(AuthPrincipal.class));

        mockMvc.perform(delete("/api/bars/99").with(asBarOwner()))
                .andExpect(status().isNotFound());
    }
}

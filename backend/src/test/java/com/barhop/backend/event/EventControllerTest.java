package com.barhop.backend.event;

import com.barhop.backend.event.dto.CreateEventRequest;
import com.barhop.backend.event.dto.EventResponse;
import com.barhop.backend.event.dto.UpdateEventRequest;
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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Controller tests (standalone MockMvc) – Spring 7 compatible.
 * No deprecated MappingJackson2HttpMessageConverter usage.
 */
@ExtendWith(MockitoExtension.class)
class EventControllerTest {

    @Mock
    private EventService eventService;

    @InjectMocks
    private EventController eventController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    private static final LocalDateTime FUTURE_START = LocalDateTime.now().plusDays(7);
    private static final LocalDateTime FUTURE_END   = LocalDateTime.now().plusDays(7).plusHours(2);

    private EventResponse sampleResponse;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper()
                .findAndRegisterModules()
                .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);

        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(eventController)
                .setValidator(validator)
                .build();

        sampleResponse = new EventResponse(
                1L, 1L, "Demo Bar",
                "Quiz Night", "A fun quiz",
                FUTURE_START, FUTURE_END,
                "QUIZ_NIGHT", 30,
                EventStatus.ACTIVE,
                LocalDateTime.now()
        );
    }

    // GET
    @Test
    void getAll_returns200WithEventList() throws Exception {
        when(eventService.findAllActive()).thenReturn(List.of(sampleResponse));

        mockMvc.perform(get("/api/events"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Quiz Night"))
                .andExpect(jsonPath("$[0].status").value("ACTIVE"))
                .andExpect(jsonPath("$[0].barName").value("Demo Bar"));
    }

    @Test
    void getAll_returns200WithEmptyList_whenNoActiveEvents() throws Exception {
        when(eventService.findAllActive()).thenReturn(List.of());

        mockMvc.perform(get("/api/events"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void getById_returns200WithDetails_whenFound() throws Exception {
        when(eventService.findById(1L)).thenReturn(sampleResponse);

        mockMvc.perform(get("/api/events/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Quiz Night"))
                .andExpect(jsonPath("$.barId").value(1))
                .andExpect(jsonPath("$.maxParticipants").value(30));
    }

    @Test
    void getById_returns404_whenNotFound() throws Exception {
        when(eventService.findById(99L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Event not found with id: 99"));

        mockMvc.perform(get("/api/events/99"))
                .andExpect(status().isNotFound());
    }

    //SEARCH
    @Test
    void search_withNoParams_defaultsToActiveStatus() throws Exception {
        when(eventService.search(null, null, null, EventStatus.ACTIVE))
                .thenReturn(List.of(sampleResponse));

        mockMvc.perform(get("/api/events/search"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        verify(eventService).search(null, null, null, EventStatus.ACTIVE);
    }

    @Test
    void search_filtersByCategory_passesValueToService() throws Exception {
        when(eventService.search(eq("QUIZ_NIGHT"), isNull(), isNull(), eq(EventStatus.ACTIVE)))
                .thenReturn(List.of(sampleResponse));

        mockMvc.perform(get("/api/events/search").param("category", "QUIZ_NIGHT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].category").value("QUIZ_NIGHT"));
    }

    @Test
    void search_filtersByDate_parsesLocalDateCorrectly() throws Exception {
        LocalDate date = LocalDate.of(2026, 7, 10);

        when(eventService.search(isNull(), eq(date), isNull(), eq(EventStatus.ACTIVE)))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/events/search").param("date", "2026-07-10"))
                .andExpect(status().isOk());

        verify(eventService).search(null, date, null, EventStatus.ACTIVE);
    }

    @Test
    void search_withCancelledStatus_passesStatusToService() throws Exception {
        EventResponse cancelledResponse = new EventResponse(
                2L, 1L, "Demo Bar", "Old Event", null,
                FUTURE_START, FUTURE_END, "OTHER", 10,
                EventStatus.CANCELLED, LocalDateTime.now()
        );

        when(eventService.search(isNull(), isNull(), isNull(), eq(EventStatus.CANCELLED)))
                .thenReturn(List.of(cancelledResponse));

        mockMvc.perform(get("/api/events/search").param("status", "CANCELLED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("CANCELLED"));

        verify(eventService).search(null, null, null, EventStatus.CANCELLED);
    }

    // EVENTS
    @Test
    void getByBar_returns200WithEventList_whenBarExists() throws Exception {
        when(eventService.findByBarId(1L)).thenReturn(List.of(sampleResponse));

        mockMvc.perform(get("/api/bars/1/events"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].barId").value(1));
    }

    @Test
    void getByBar_returns404_whenBarNotFound() throws Exception {
        when(eventService.findByBarId(99L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Bar not found with id: 99"));

        mockMvc.perform(get("/api/bars/99/events"))
                .andExpect(status().isNotFound());
    }

    @Test
    void create_returns201WithLocationHeader_whenValid() throws Exception {
        CreateEventRequest request = new CreateEventRequest(
                "Quiz Night", "A fun quiz", FUTURE_START, FUTURE_END, "QUIZ_NIGHT", 30
        );

        when(eventService.create(eq(1L), any(CreateEventRequest.class)))
                .thenReturn(sampleResponse);

        mockMvc.perform(post("/api/bars/1/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/events/1")))
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void create_returns400_whenTitleIsBlank() throws Exception {
        CreateEventRequest invalid = new CreateEventRequest(
                "", "desc", FUTURE_START, FUTURE_END, "QUIZ_NIGHT", 30
        );

        mockMvc.perform(post("/api/bars/1/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());

        verify(eventService, never()).create(any(), any());
    }

    @Test
    void create_returns400_whenMaxParticipantsIsZero() throws Exception {
        CreateEventRequest invalid = new CreateEventRequest(
                "Test", "desc", FUTURE_START, FUTURE_END, "QUIZ_NIGHT", 0
        );

        mockMvc.perform(post("/api/bars/1/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());

        verify(eventService, never()).create(any(), any());
    }

    @Test
    void create_returns404_whenBarNotFound() throws Exception {
        CreateEventRequest request = new CreateEventRequest(
                "Test", "desc", FUTURE_START, FUTURE_END, "QUIZ_NIGHT", 10
        );

        when(eventService.create(eq(99L), any()))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Bar not found with id: 99"));

        mockMvc.perform(post("/api/bars/99/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void update_returns200WithUpdatedEvent_whenValid() throws Exception {
        UpdateEventRequest request = new UpdateEventRequest(
                "Updated Quiz", "New desc", FUTURE_START, FUTURE_END, "KARAOKE", 25
        );
        EventResponse updated = new EventResponse(
                1L, 1L, "Demo Bar", "Updated Quiz", "New desc",
                FUTURE_START, FUTURE_END, "KARAOKE", 25,
                EventStatus.ACTIVE, LocalDateTime.now()
        );

        when(eventService.update(eq(1L), any(UpdateEventRequest.class))).thenReturn(updated);

        mockMvc.perform(put("/api/events/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Quiz"))
                .andExpect(jsonPath("$.category").value("KARAOKE"))
                .andExpect(jsonPath("$.maxParticipants").value(25));
    }

    @Test
    void update_returns400_whenTitleIsBlank() throws Exception {
        UpdateEventRequest invalid = new UpdateEventRequest(
                "", "desc", FUTURE_START, FUTURE_END, "OTHER", 10
        );

        mockMvc.perform(put("/api/events/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());

        verify(eventService, never()).update(any(), any());
    }

    @Test
    void update_returns404_whenEventNotFound() throws Exception {
        UpdateEventRequest request = new UpdateEventRequest(
                "Updated", "desc", FUTURE_START, FUTURE_END, "OTHER", 10
        );

        when(eventService.update(eq(99L), any()))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Event not found with id: 99"));

        mockMvc.perform(put("/api/events/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void update_returns409_whenEventIsNotActive() throws Exception {
        UpdateEventRequest request = new UpdateEventRequest(
                "Updated", "desc", FUTURE_START, FUTURE_END, "OTHER", 10
        );

        when(eventService.update(eq(2L), any()))
                .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT,
                        "Cannot update an event with status CANCELLED"));

        mockMvc.perform(put("/api/events/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    void cancel_returns204NoContent_whenCancelled() throws Exception {
        doNothing().when(eventService).cancel(1L);

        mockMvc.perform(delete("/api/events/1"))
                .andExpect(status().isNoContent());

        verify(eventService).cancel(1L);
    }

    @Test
    void cancel_returns404_whenEventNotFound() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND,
                "Event not found with id: 99"))
                .when(eventService).cancel(99L);

        mockMvc.perform(delete("/api/events/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void cancel_returns409_whenEventAlreadyFinished() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.CONFLICT,
                "Cannot cancel an event that has already finished"))
                .when(eventService).cancel(3L);

        mockMvc.perform(delete("/api/events/3"))
                .andExpect(status().isConflict());
    }
}
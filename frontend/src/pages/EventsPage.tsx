import { useEffect, useMemo, useState } from "react";
import { useNavigate } from "react-router-dom";
import { apiClient } from "../api/apiClient";
import { useAuth } from "../auth/AuthContext";
import {
  EMPTY_EVENT_FILTERS,
  EventFilters,
  type EventFilterValues,
} from "../components/EventFilters";
import { EventList, type EventWithCapacity } from "../components/EventList";
import type { Bar, Capacity, Event, Participation } from "../types/auth";

export function EventsPage() {
  const { user, loading } = useAuth();
  const navigate = useNavigate();
  const [events, setEvents] = useState<EventWithCapacity[]>([]);
  const [participations, setParticipations] = useState<Participation[]>([]);
  const [fetching, setFetching] = useState(true);
  const [actionEventId, setActionEventId] = useState<number | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);
  const [filters, setFilters] = useState<EventFilterValues>(EMPTY_EVENT_FILTERS);
  const [selectedBarId, setSelectedBarId] = useState<string>("");
  const [manageableBars, setManageableBars] = useState<Bar[]>([]);

  useEffect(() => {
    if (!user || (user.role !== "ADMIN" && user.role !== "BAR_OWNER")) {
      setManageableBars([]);
      return;
    }
    apiClient
        .get<Bar[]>("/bars/mine")
        .then((response) => setManageableBars(response.data))
        .catch(() => setManageableBars([]));
  }, [user]);

  useEffect(() => {
    if (manageableBars.length === 0) {
      setSelectedBarId("");
      return;
    }
    setSelectedBarId((current) => {
      if (current && manageableBars.some((bar) => String(bar.id) === current)) {
        return current;
      }
      return String(manageableBars[0].id);
    });
  }, [manageableBars]);

  const participationByEventId = useMemo(
    () => new Map(participations.map((participation) => [participation.eventId, participation])),
    [participations],
  );

  const hasFilters = Boolean(filters.category || filters.date || filters.barId);

  const fetchEvents = (): Promise<Event[]> => {
    if (hasFilters) {
      const params = new URLSearchParams();
      if (filters.category) params.set("category", filters.category);
      if (filters.date) params.set("date", filters.date);
      if (filters.barId) params.set("barId", filters.barId);
      return apiClient
        .get<Event[]>(`/events/search?${params.toString()}`)
        .then((response) => response.data);
    }
    return apiClient.get<Event[]>("/events").then((response) => response.data);
  };

  const loadEvents = () => {
    setFetching(true);
    return fetchEvents()
      .then(async (raw) => {
        const eventsWithCapacity = await Promise.all(
          raw.map(async (event) => {
            try {
              const capacityResponse = await apiClient.get<Capacity>(`/events/${event.id}/capacity`);
              return { ...event, capacity: capacityResponse.data };
            } catch {
              return event;
            }
          }),
        );
        setEvents(eventsWithCapacity);
      })
      .catch(() => setError("Nie udało się pobrać eventów."))
      .finally(() => setFetching(false));
  };

  useEffect(() => {
    loadEvents();
  }, [filters.category, filters.date, filters.barId]);

  useEffect(() => {
    if (loading) {
      return;
    }

    if (!user) {
      Promise.resolve().then(() => setParticipations([]));
      return;
    }

    apiClient
      .get<Participation[]>("/users/me/participations")
      .then((response) => setParticipations(response.data))
      .catch(() => setError("Nie udało się pobrać Twoich zapisów."));
  }, [loading, user]);

  const handleJoin = (event: Event) => {
    if (!user) {
      setError("Zaloguj się, żeby dołączyć do eventu.");
      return;
    }

    setActionEventId(event.id);
    setError(null);
    setNotice(null);

    apiClient
      .post<Participation>(`/events/${event.id}/join`)
      .then((response) => {
        setParticipations((current) => [
          ...current.filter((participation) => participation.eventId !== event.id),
          response.data,
        ]);
        setNotice(
          response.data.status === "WAITLIST"
            ? "Event jest pełny, dodano Cię na waitlistę."
            : "Dołączono do eventu.",
        );
        return loadEvents();
      })
      .catch(() => setError("Nie udało się dołączyć do eventu."))
      .finally(() => setActionEventId(null));
  };

  const handleLeave = (event: Event) => {
    setActionEventId(event.id);
    setError(null);
    setNotice(null);

    apiClient
      .delete<Participation>(`/events/${event.id}/leave`)
      .then(() => {
        setParticipations((current) =>
          current.filter((participation) => participation.eventId !== event.id),
        );
        setNotice("Opuściłeś event.");
        return loadEvents();
      })
      .catch(() => setError("Nie udało się opuścić eventu."))
      .finally(() => setActionEventId(null));
  };

  return (
    <main>
      <section className="page-header">
        <h1>Eventy</h1>
        <p>Przeglądaj aktywne wydarzenia, filtruj po barze, kategorii lub dacie i dołączaj do listy.</p>
      </section>

      {manageableBars.length > 0 ? (
        <section className="create-event-launcher">
          <div>
            <h2>Dodaj event do swojego baru</h2>
            <p>Tylko dla właścicieli lokali i adminów.</p>
          </div>
          <div className="create-event-controls">
            <label>
              Bar
              <select
                value={selectedBarId}
                onChange={(event) => setSelectedBarId(event.target.value)}
              >
                {manageableBars.map((bar) => (
                  <option key={bar.id} value={String(bar.id)}>
                    {bar.name}
                  </option>
                ))}
              </select>
            </label>
            <button
              type="button"
              disabled={!selectedBarId}
              onClick={() => navigate(`/bars/${selectedBarId}/events/new`)}
            >
              + Dodaj event
            </button>
          </div>
        </section>
      ) : null}

      <EventFilters value={filters} onChange={setFilters} />

      {notice ? <p className="form-success page-message">{notice}</p> : null}
      {error ? <p className="form-error page-message">{error}</p> : null}
      {fetching ? <p className="page-message">Ładowanie eventów...</p> : null}

      {!fetching ? (
        <EventList
          events={events}
          participationByEventId={participationByEventId}
          isLoggedIn={!!user}
          actionEventId={actionEventId}
          onJoin={handleJoin}
          onLeave={handleLeave}
          emptyMessage={
            hasFilters ? "Brak eventów dla wybranych filtrów." : "Brak aktywnych eventów."
          }
        />
      ) : null}
    </main>
  );
}

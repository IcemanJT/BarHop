import { useEffect, useMemo, useState } from "react";
import { Link } from "react-router-dom";
import { apiClient } from "../api/apiClient";
import { useAuth } from "../auth/AuthContext";
import type { Capacity, Event, Participation } from "../types/auth";

type EventWithCapacity = Event & {
  capacity?: Capacity;
};

const formatDate = (value: string) =>
  new Intl.DateTimeFormat("pl-PL", {
    dateStyle: "medium",
    timeStyle: "short",
  }).format(new Date(value));

const statusLabel = (status: Participation["status"]) => {
  switch (status) {
    case "JOINED":
      return "Jesteś na liście";
    case "WAITLIST":
      return "Jesteś na waitliście";
    case "LEFT":
      return "Opuściłeś";
    default:
      return status;
  }
};

export function EventsPage() {
  const { user, loading } = useAuth();
  const [events, setEvents] = useState<EventWithCapacity[]>([]);
  const [participations, setParticipations] = useState<Participation[]>([]);
  const [fetching, setFetching] = useState(true);
  const [actionEventId, setActionEventId] = useState<number | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);

  const participationByEventId = useMemo(
    () => new Map(participations.map((participation) => [participation.eventId, participation])),
    [participations],
  );

  const loadEvents = () => {
    return apiClient
      .get<Event[]>("/events")
      .then(async (response) => {
        const eventsWithCapacity = await Promise.all(
          response.data.map(async (event) => {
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
    loadEvents().finally(() => setFetching(false));
  }, []);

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

  const handleJoin = (event: EventWithCapacity) => {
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

  const handleLeave = (event: EventWithCapacity) => {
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
        <p>Przeglądaj aktywne wydarzenia, sprawdzaj dostępne miejsca i dołączaj do listy.</p>
      </section>

      {notice ? <p className="form-success page-message">{notice}</p> : null}
      {error ? <p className="form-error page-message">{error}</p> : null}
      {fetching ? <p className="page-message">Ładowanie eventów...</p> : null}
      {!fetching && events.length === 0 ? (
        <p className="page-message">Brak aktywnych eventów.</p>
      ) : null}

      <div className="event-list">
        {events.map((event) => {
          const participation = participationByEventId.get(event.id);
          const capacity = event.capacity;
          const isBusy = actionEventId === event.id;

          return (
            <article key={event.id} className="event-card">
              <div className="event-card-header">
                <div>
                  <h2>{event.title}</h2>
                  <p>{event.barName}</p>
                </div>
                {event.category ? <span className="badge">{event.category}</span> : null}
              </div>

              <p>{event.description ?? "Brak opisu."}</p>
              <p>{formatDate(event.startTime)}</p>

              {capacity ? (
                <div className="capacity-panel">
                  <span>
                    {capacity.joinedCount}/{capacity.maxParticipants} miejsc zajętych
                  </span>
                  <span>{capacity.availableSpots} wolnych miejsc</span>
                  {capacity.waitlistCount > 0 ? (
                    <span>{capacity.waitlistCount} osób na waitliście</span>
                  ) : null}
                </div>
              ) : null}

              <div className="event-actions">
                {participation ? (
                  <>
                    <span className="badge">{statusLabel(participation.status)}</span>
                    <button
                      className="button-secondary"
                      disabled={isBusy}
                      onClick={() => handleLeave(event)}
                      type="button"
                    >
                      Opuść event
                    </button>
                  </>
                ) : user ? (
                  <button disabled={isBusy} onClick={() => handleJoin(event)} type="button">
                    {capacity?.full ? "Dołącz do waitlisty" : "Dołącz"}
                  </button>
                ) : (
                  <Link className="button-link" to="/login">
                    Zaloguj się i dołącz
                  </Link>
                )}
                <Link to={`/events/${event.id}/participants`}>Uczestnicy</Link>
              </div>
            </article>
          );
        })}
      </div>
    </main>
  );
}

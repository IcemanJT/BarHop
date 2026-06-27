import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { apiClient } from "../api/apiClient";
import { useAuth } from "../auth/AuthContext";
import type { UserEvent } from "../types/auth";

export function MyEventsPage() {
  const { user, loading } = useAuth();
  const [events, setEvents] = useState<UserEvent[]>([]);
  const [fetching, setFetching] = useState(false);
  const [leavingEventId, setLeavingEventId] = useState<number | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);

  useEffect(() => {
    if (!user) {
      return;
    }

    Promise.resolve().then(() => {
      setFetching(true);
      setError(null);
      apiClient
        .get<UserEvent[]>("/users/me/events")
        .then((response) => setEvents(response.data))
        .catch(() => setError("Nie udało się pobrać Twoich eventów."))
        .finally(() => setFetching(false));
    });
  }, [user]);

  const handleLeave = (eventId: number) => {
    setLeavingEventId(eventId);
    setError(null);
    setNotice(null);

    apiClient
      .delete(`/events/${eventId}/leave`)
      .then(() => {
        setEvents((current) => current.filter((event) => event.eventId !== eventId));
        setNotice("Opuściłeś event.");
      })
      .catch(() => setError("Nie udało się opuścić eventu."))
      .finally(() => setLeavingEventId(null));
  };

  if (loading) {
    return <main>Ładowanie...</main>;
  }

  if (!user) {
    return (
      <main className="auth-card">
        <h1>Moje eventy</h1>
        <p>Musisz się zalogować, żeby zobaczyć swoje eventy.</p>
        <Link to="/login">Przejdź do logowania</Link>
      </main>
    );
  }

  return (
    <main>
      <section className="page-header">
        <h1>Moje eventy</h1>
        <p>Wydarzenia, do których dołączyłeś albo trafiłeś na waitlistę.</p>
      </section>

      {notice ? <p className="form-success page-message">{notice}</p> : null}
      {fetching ? <p>Ładowanie eventów...</p> : null}
      {error ? <p className="form-error">{error}</p> : null}
      {!fetching && events.length === 0 ? <p>Nie dołączyłeś jeszcze do żadnego eventu.</p> : null}

      <div className="event-list">
        {events.map((event) => (
          <article key={event.eventId} className="event-card">
            <div>
              <h2>{event.title}</h2>
              <p>{event.barName}</p>
            </div>
            <span className="badge">{event.participationStatus}</span>
            <p>{event.description ?? "Brak opisu."}</p>
            <p>
              {new Intl.DateTimeFormat("pl-PL", {
                dateStyle: "medium",
                timeStyle: "short",
              }).format(new Date(event.startTime))}
            </p>
            {event.category ? <p>Kategoria: {event.category}</p> : null}
            <div className="event-actions">
              <button
                className="button-secondary"
                disabled={leavingEventId === event.eventId}
                onClick={() => handleLeave(event.eventId)}
                type="button"
              >
                Opuść event
              </button>
            </div>
          </article>
        ))}
      </div>
    </main>
  );
}

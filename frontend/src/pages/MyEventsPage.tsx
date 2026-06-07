import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { apiClient } from "../api/apiClient";
import { useAuth } from "../auth/AuthContext";
import type { UserEvent } from "../types/auth";

export function MyEventsPage() {
  const { user, loading } = useAuth();
  const [events, setEvents] = useState<UserEvent[]>([]);
  const [fetching, setFetching] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!user) {
      return;
    }

    setFetching(true);
    apiClient
      .get<UserEvent[]>("/users/me/events")
      .then((response) => setEvents(response.data))
      .catch(() => setError("Nie udało się pobrać Twoich eventów."))
      .finally(() => setFetching(false));
  }, [user]);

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
          </article>
        ))}
      </div>
    </main>
  );
}

import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { apiClient } from "../api/apiClient";
import { useAuth } from "../auth/AuthContext";
import { EventDetails } from "../components/EventDetails";
import type { Capacity, Event, Participation } from "../types/auth";

export function EventDetailsPage() {
  const { id } = useParams();
  const { user, loading } = useAuth();
  const [event, setEvent] = useState<Event | null>(null);
  const [capacity, setCapacity] = useState<Capacity | null>(null);
  const [participation, setParticipation] = useState<Participation | null>(null);
  const [fetching, setFetching] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);
  const [acting, setActing] = useState(false);
  const [cancelling, setCancelling] = useState(false);

  const canManage = !!user && (user.role === "ADMIN" || user.role === "BAR_OWNER");

  const loadEvent = () => {
    if (!id) {
      return Promise.resolve();
    }
    setFetching(true);
    return Promise.all([
      apiClient.get<Event>(`/events/${id}`),
      apiClient
        .get<Capacity>(`/events/${id}/capacity`)
        .then((response) => response.data)
        .catch(() => null),
    ])
      .then(([eventResponse, capacityData]) => {
        setEvent(eventResponse.data);
        setCapacity(capacityData);
      })
      .catch(() => setError("Nie udało się pobrać szczegółów eventu."))
      .finally(() => setFetching(false));
  };

  useEffect(() => {
    loadEvent();
  }, [id]);

  useEffect(() => {
    if (loading || !user || !id) {
      setParticipation(null);
      return;
    }
    apiClient
      .get<Participation[]>("/users/me/participations")
      .then((response) => {
        const match = response.data.find((item) => item.eventId === Number(id));
        setParticipation(match ?? null);
      })
      .catch(() => {
        /* participation is optional */
      });
  }, [user, loading, id]);

  const handleJoin = () => {
    if (!event) {
      return;
    }
    setActing(true);
    setError(null);
    setNotice(null);
    apiClient
      .post<Participation>(`/events/${event.id}/join`)
      .then((response) => {
        setParticipation(response.data);
        setNotice(
          response.data.status === "WAITLIST"
            ? "Event jest pełny, dodano Cię na waitlistę."
            : "Dołączono do eventu.",
        );
        return loadEvent();
      })
      .catch(() => setError("Nie udało się dołączyć do eventu."))
      .finally(() => setActing(false));
  };

  const handleLeave = () => {
    if (!event) {
      return;
    }
    setActing(true);
    setError(null);
    setNotice(null);
    apiClient
      .delete(`/events/${event.id}/leave`)
      .then(() => {
        setParticipation(null);
        setNotice("Opuściłeś event.");
        return loadEvent();
      })
      .catch(() => setError("Nie udało się opuścić eventu."))
      .finally(() => setActing(false));
  };

  const handleCancel = () => {
    if (!event) {
      return;
    }
    if (!window.confirm("Na pewno odwołać ten event?")) {
      return;
    }
    setCancelling(true);
    setError(null);
    setNotice(null);
    apiClient
      .delete(`/events/${event.id}`)
      .then(() => {
        setNotice("Event odwołany.");
        return loadEvent();
      })
      .catch(() => setError("Nie udało się odwołać eventu."))
      .finally(() => setCancelling(false));
  };

  return (
    <main>
      <section className="page-header">
        <Link to="/events">← Wróć do eventów</Link>
        {notice ? <p className="form-success page-message">{notice}</p> : null}
        {error ? <p className="form-error page-message">{error}</p> : null}
      </section>

      {fetching ? <p className="page-message">Ładowanie eventu...</p> : null}
      {!fetching && !event ? <p className="page-message">Nie znaleziono eventu.</p> : null}

      {event ? (
        <div className="event-list">
          <EventDetails event={event} capacity={capacity}>
            <div className="event-actions">
              {participation ? (
                <button
                  className="button-secondary"
                  disabled={acting}
                  onClick={handleLeave}
                  type="button"
                >
                  Opuść event
                </button>
              ) : event.status === "ACTIVE" && user ? (
                <button disabled={acting} onClick={handleJoin} type="button">
                  {capacity?.full ? "Dołącz do waitlisty" : "Dołącz"}
                </button>
              ) : event.status === "ACTIVE" ? (
                <Link className="button-link" to="/login">
                  Zaloguj się i dołącz
                </Link>
              ) : null}
              <Link to={`/events/${event.id}/participants`}>Uczestnicy</Link>
              {canManage && event.status === "ACTIVE" ? (
                <button
                  className="button-secondary"
                  disabled={cancelling}
                  onClick={handleCancel}
                  type="button"
                >
                  Odwołaj event
                </button>
              ) : null}
            </div>
          </EventDetails>
        </div>
      ) : null}
    </main>
  );
}

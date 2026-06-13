import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { apiClient } from "../api/apiClient";
import type { Capacity, Event, Participation } from "../types/auth";

const statusLabel = (status: Participation["status"]) => {
  switch (status) {
    case "JOINED":
      return "Na liście";
    case "WAITLIST":
      return "Waitlista";
    case "LEFT":
      return "Opuścił";
    default:
      return status;
  }
};

export function EventParticipantsPage() {
  const { eventId } = useParams();
  const [event, setEvent] = useState<Event | null>(null);
  const [capacity, setCapacity] = useState<Capacity | null>(null);
  const [participants, setParticipants] = useState<Participation[]>([]);
  const [fetching, setFetching] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!eventId) {
      Promise.resolve().then(() => {
        setError("Brak identyfikatora eventu.");
        setFetching(false);
      });
      return;
    }

    Promise.all([
      apiClient.get<Event>(`/events/${eventId}`),
      apiClient.get<Capacity>(`/events/${eventId}/capacity`),
      apiClient.get<Participation[]>(`/events/${eventId}/participants`),
    ])
      .then(([eventResponse, capacityResponse, participantsResponse]) => {
        setEvent(eventResponse.data);
        setCapacity(capacityResponse.data);
        setParticipants(participantsResponse.data);
      })
      .catch(() => setError("Nie udało się pobrać uczestników eventu."))
      .finally(() => setFetching(false));
  }, [eventId]);

  return (
    <main>
      <section className="page-header">
        <Link to="/events">← Wróć do eventów</Link>
        <h1>{event?.title ?? "Uczestnicy eventu"}</h1>
        <p>{event ? `${event.barName} · ${event.category ?? "bez kategorii"}` : "Lista zapisów"}</p>
      </section>

      {error ? <p className="form-error page-message">{error}</p> : null}
      {fetching ? <p className="page-message">Ładowanie uczestników...</p> : null}

      {capacity ? (
        <section className="event-list">
          <div className="capacity-panel">
            <span>
              {capacity.joinedCount}/{capacity.maxParticipants} miejsc zajętych
            </span>
            <span>{capacity.availableSpots} wolnych miejsc</span>
            <span>{capacity.waitlistCount} osób na waitliście</span>
          </div>
        </section>
      ) : null}

      {!fetching && participants.length === 0 ? (
        <p className="page-message">Ten event nie ma jeszcze uczestników.</p>
      ) : null}

      <div className="event-list">
        {participants.map((participant) => (
          <article key={participant.id} className="event-card">
            <div className="event-card-header">
              <div>
                <h2>Użytkownik #{participant.userId}</h2>
                <p>
                  Dołączył:{" "}
                  {new Intl.DateTimeFormat("pl-PL", {
                    dateStyle: "medium",
                    timeStyle: "short",
                  }).format(new Date(participant.joinedAt))}
                </p>
              </div>
              <span className="badge">{statusLabel(participant.status)}</span>
            </div>
          </article>
        ))}
      </div>
    </main>
  );
}

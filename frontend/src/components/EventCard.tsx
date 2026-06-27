import { Link } from "react-router-dom";
import type { Capacity, Event, Participation } from "../types/auth";

const formatDate = (value: string) =>
  new Intl.DateTimeFormat("pl-PL", {
    dateStyle: "medium",
    timeStyle: "short",
  }).format(new Date(value));

const participationLabel = (status: Participation["status"]) => {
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

type EventCardProps = {
  event: Event;
  capacity?: Capacity;
  participation?: Participation;
  isBusy?: boolean;
  isLoggedIn?: boolean;
  onJoin?: (event: Event) => void;
  onLeave?: (event: Event) => void;
};

export function EventCard({
  event,
  capacity,
  participation,
  isBusy,
  isLoggedIn,
  onJoin,
  onLeave,
}: EventCardProps) {
  const canJoin = onJoin && event.status === "ACTIVE";

  return (
    <article className="event-card">
      <div className="event-card-header">
        <div>
          <h2>
            <Link to={`/events/${event.id}`}>{event.title}</Link>
          </h2>
          <p>
            <Link to={`/bars/${event.barId}/events`}>{event.barName}</Link>
          </p>
        </div>
        <div className="event-card-tags">
          {event.category ? <span className="badge">{event.category}</span> : null}
          {event.status !== "ACTIVE" ? <span className="badge">{event.status}</span> : null}
        </div>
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
            <span className="badge">{participationLabel(participation.status)}</span>
            {onLeave ? (
              <button
                className="button-secondary"
                disabled={isBusy}
                onClick={() => onLeave(event)}
                type="button"
              >
                Opuść event
              </button>
            ) : null}
          </>
        ) : canJoin && isLoggedIn ? (
          <button disabled={isBusy} onClick={() => onJoin(event)} type="button">
            {capacity?.full ? "Dołącz do waitlisty" : "Dołącz"}
          </button>
        ) : canJoin ? (
          <Link className="button-link" to="/login">
            Zaloguj się i dołącz
          </Link>
        ) : null}
        <Link to={`/events/${event.id}`}>Szczegóły</Link>
        <Link to={`/events/${event.id}/participants`}>Uczestnicy</Link>
      </div>
    </article>
  );
}

import type { ReactNode } from "react";
import { Link } from "react-router-dom";
import type { Capacity, Event } from "../types/auth";

const formatDate = (value: string) =>
  new Intl.DateTimeFormat("pl-PL", {
    dateStyle: "long",
    timeStyle: "short",
  }).format(new Date(value));

const statusLabel = (status: Event["status"]) => {
  switch (status) {
    case "ACTIVE":
      return "Aktywny";
    case "CANCELLED":
      return "Odwołany";
    case "FINISHED":
      return "Zakończony";
    default:
      return status;
  }
};

type EventDetailsProps = {
  event: Event;
  capacity?: Capacity | null;
  children?: ReactNode;
};

export function EventDetails({ event, capacity, children }: EventDetailsProps) {
  return (
    <article className="event-card event-details">
      <div className="event-card-header">
        <div>
          <h1>{event.title}</h1>
          <p>
            <Link to={`/bars/${event.barId}/events`}>{event.barName}</Link>
          </p>
        </div>
        <div className="event-card-tags">
          {event.category ? <span className="badge">{event.category}</span> : null}
          <span className="badge">{statusLabel(event.status)}</span>
        </div>
      </div>

      <p>{event.description ?? "Brak opisu."}</p>

      <dl className="profile-details">
        <div>
          <dt>Początek</dt>
          <dd>{formatDate(event.startTime)}</dd>
        </div>
        <div>
          <dt>Koniec</dt>
          <dd>{formatDate(event.endTime)}</dd>
        </div>
        <div>
          <dt>Limit uczestników</dt>
          <dd>{event.maxParticipants}</dd>
        </div>
      </dl>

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

      {children}
    </article>
  );
}

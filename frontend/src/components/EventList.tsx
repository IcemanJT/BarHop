import type { Capacity, Event, Participation } from "../types/auth";
import { EventCard } from "./EventCard";

export type EventWithCapacity = Event & { capacity?: Capacity };

type EventListProps = {
  events: EventWithCapacity[];
  participationByEventId?: Map<number, Participation>;
  isLoggedIn?: boolean;
  actionEventId?: number | null;
  onJoin?: (event: Event) => void;
  onLeave?: (event: Event) => void;
  emptyMessage?: string;
};

export function EventList({
  events,
  participationByEventId,
  isLoggedIn,
  actionEventId,
  onJoin,
  onLeave,
  emptyMessage = "Brak eventów.",
}: EventListProps) {
  if (events.length === 0) {
    return <p className="page-message">{emptyMessage}</p>;
  }

  return (
    <div className="event-list">
      {events.map((event) => (
        <EventCard
          key={event.id}
          event={event}
          capacity={event.capacity}
          participation={participationByEventId?.get(event.id)}
          isBusy={actionEventId === event.id}
          isLoggedIn={isLoggedIn}
          onJoin={onJoin}
          onLeave={onLeave}
        />
      ))}
    </div>
  );
}

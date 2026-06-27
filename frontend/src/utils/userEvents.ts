import type {UserEvent} from "../types/auth";

export function isFutureRegisteredUserEvent(event: UserEvent, now = Date.now()): boolean {
    if (event.eventStatus !== "ACTIVE") {
        return false;
    }
    if (event.participationStatus === "LEFT") {
        return false;
    }
    return new Date(event.startTime).getTime() > now;
}

export function groupFutureRegisteredEventsByBar(events: UserEvent[]): Map<number, UserEvent[]> {
    const grouped = new Map<number, UserEvent[]>();

    for (const event of events) {
        if (!isFutureRegisteredUserEvent(event)) {
            continue;
        }

        const existing = grouped.get(event.barId) ?? [];
        existing.push(event);
        grouped.set(event.barId, existing);
    }

    return grouped;
}

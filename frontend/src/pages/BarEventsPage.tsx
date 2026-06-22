import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { apiClient } from "../api/apiClient";
import { useAuth } from "../auth/AuthContext";
import { EventList, type EventWithCapacity } from "../components/EventList";
import type { Bar, Capacity, Event } from "../types/auth";
import {canManageBar} from "../utils/barPermissions";

export function BarEventsPage() {
  const { barId } = useParams();
  const { user } = useAuth();
  const [bar, setBar] = useState<Bar | null>(null);
  const [events, setEvents] = useState<EventWithCapacity[]>([]);
  const [fetching, setFetching] = useState(true);
  const [error, setError] = useState<string | null>(null);

    const canCreate = canManageBar(user, bar);

  useEffect(() => {
    if (!barId) {
      setError("Brak identyfikatora baru.");
      setFetching(false);
      return;
    }
    Promise.all([
      apiClient.get<Bar>(`/bars/${barId}`),
      apiClient.get<Event[]>(`/bars/${barId}/events`),
    ])
      .then(async ([barResponse, eventsResponse]) => {
        setBar(barResponse.data);
        const withCapacity = await Promise.all(
          eventsResponse.data.map(async (event) => {
            try {
              const capacityResponse = await apiClient.get<Capacity>(`/events/${event.id}/capacity`);
              return { ...event, capacity: capacityResponse.data };
            } catch {
              return event;
            }
          }),
        );
        setEvents(withCapacity);
      })
      .catch(() => setError("Nie udało się pobrać eventów baru."))
      .finally(() => setFetching(false));
  }, [barId]);

  return (
    <main>
      <section className="page-header bar-events-header">
        <Link to="/bars">← Wróć do barów</Link>
          <Link to={barId ? `/bars/${barId}` : "/bars"}>Szczegóły baru</Link>
        <h1>{bar?.name ?? "Eventy w barze"}</h1>
        {bar ? <p className="bar-address">{bar.address}</p> : null}
        {canCreate && barId ? (
          <div className="bar-events-cta">
            <Link className="button-link" to={`/bars/${barId}/events/new`}>
              + Dodaj event
            </Link>
          </div>
        ) : null}
      </section>

      {fetching ? <p className="page-message">Ładowanie eventów...</p> : null}
      {error ? <p className="form-error page-message">{error}</p> : null}

      {!fetching ? (
        <EventList
          events={events}
          isLoggedIn={!!user}
          emptyMessage="Ten bar nie ma jeszcze eventów."
        />
      ) : null}
    </main>
  );
}

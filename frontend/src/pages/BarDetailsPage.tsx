import {useEffect, useState} from "react";
import {Link, useParams} from "react-router-dom";
import {apiClient} from "../api/apiClient";
import {useAuth} from "../auth/AuthContext";
import {BarDetails} from "../components/BarDetails";
import {EventList, type EventWithCapacity} from "../components/EventList";
import type {Bar, Capacity, Event} from "../types/auth";
import {canManageBar} from "../utils/barPermissions";

export function BarDetailsPage() {
    const {id} = useParams();
    const {user} = useAuth();
    const [bar, setBar] = useState<Bar | null>(null);
    const [events, setEvents] = useState<EventWithCapacity[]>([]);
    const [fetching, setFetching] = useState(true);
    const [error, setError] = useState<string | null>(null);

    const canManage = canManageBar(user, bar);

    useEffect(() => {
        if (!id) {
            setError("Brak identyfikatora baru.");
            setFetching(false);
            return;
        }

        Promise.all([
            apiClient.get<Bar>(`/bars/${id}`),
            apiClient.get<Event[]>(`/bars/${id}/events`),
        ])
            .then(async ([barResponse, eventsResponse]) => {
                setBar(barResponse.data);
                const withCapacity = await Promise.all(
                    eventsResponse.data.map(async (event) => {
                        try {
                            const capacityResponse = await apiClient.get<Capacity>(`/events/${event.id}/capacity`);
                            return {...event, capacity: capacityResponse.data};
                        } catch {
                            return event;
                        }
                    }),
                );
                setEvents(withCapacity);
            })
            .catch(() => setError("Nie udało się pobrać szczegółów baru."))
            .finally(() => setFetching(false));
    }, [id]);

    return (
        <main>
            <section className="page-header">
                <Link to="/bars">← Wróć do barów</Link>
                <Link to={id ? `/map?bar=${id}` : "/map"}>Pokaż na mapie</Link>
            </section>

            {fetching ? <p className="page-message">Ładowanie baru...</p> : null}
            {error ? <p className="form-error page-message">{error}</p> : null}
            {!fetching && !bar ? <p className="page-message">Nie znaleziono baru.</p> : null}

            {bar ? (
                <div className="event-list">
                    <BarDetails bar={bar}>
                        {canManage ? (
                            <div className="event-actions">
                                <Link className="button-link secondary" to={`/admin/bars/${bar.id}/edit`}>
                                    Edytuj bar
                                </Link>
                                <Link className="button-link" to={`/bars/${bar.id}/events/new`}>
                                    + Dodaj event
                                </Link>
                            </div>
                        ) : null}
                    </BarDetails>

                    <section className="bar-events-section">
                        <h2>Eventy w tym barze</h2>
                        <EventList
                            events={events}
                            isLoggedIn={!!user}
                            emptyMessage="Ten bar nie ma jeszcze eventów."
                        />
                    </section>
                </div>
            ) : null}
        </main>
    );
}

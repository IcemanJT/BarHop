import {useCallback, useEffect, useMemo, useRef, useState} from "react";
import {Link, useSearchParams} from "react-router-dom";
import {apiClient} from "../api/apiClient";
import {useAuth} from "../auth/AuthContext";
import {BarMap} from "../components/BarMap";
import {EventList, type EventWithCapacity} from "../components/EventList";
import {NearbyBarsList} from "../components/NearbyBarsList";
import type {Bar, Capacity, Event, UserEvent} from "../types/auth";
import {resolveUserLocation} from "../utils/geolocation";
import type {MapViewport} from "../utils/mapViewport";
import {groupFutureRegisteredEventsByBar} from "../utils/userEvents";

const VIEWPORT_FETCH_DEBOUNCE_MS = 300;

type BarSearchMode = "nearby" | "all";

type BarLoadRequest =
    | { type: "all" }
    | { type: "nearby"; viewport: MapViewport };

export function MapPage() {
    const {user} = useAuth();
    const [searchParams, setSearchParams] = useSearchParams();
    const [bars, setBars] = useState<Bar[]>([]);
    const [selectedBarEvents, setSelectedBarEvents] = useState<EventWithCapacity[]>([]);
    const [userLocation, setUserLocation] = useState<{ lat: number; lng: number } | null>(null);
    const [locationReady, setLocationReady] = useState(false);
    const [searchMode, setSearchMode] = useState<BarSearchMode>("nearby");
    const [mapViewport, setMapViewport] = useState<MapViewport | null>(null);
    const [fetching, setFetching] = useState(false);
    const [eventsFetching, setEventsFetching] = useState(false);
    const [error, setError] = useState<string | null>(null);
    const [locationNotice, setLocationNotice] = useState<string | null>(null);
    const [userEvents, setUserEvents] = useState<UserEvent[]>([]);
    const [registeredBars, setRegisteredBars] = useState<Bar[]>([]);
    const [mapFocusKey, setMapFocusKey] = useState(0);

    const loadRequestIdRef = useRef(0);
    const registeredBarsRequestIdRef = useRef(0);

    const selectedBarId = useMemo(() => {
        const value = searchParams.get("bar");
        return value ? Number(value) : null;
    }, [searchParams]);

    const canManageBars = !!user && (user.role === "ADMIN" || user.role === "BAR_OWNER");

    const registeredEventsByBarId = useMemo(
        () => groupFutureRegisteredEventsByBar(userEvents),
        [userEvents],
    );

    const displayBars = useMemo(() => {
        const byId = new Map(bars.map((bar) => [bar.id, bar]));
        for (const bar of registeredBars) {
            if (!byId.has(bar.id)) {
                byId.set(bar.id, bar);
            }
        }
        return [...byId.values()];
    }, [bars, registeredBars]);

    const loadBars = useCallback(async (request: BarLoadRequest) => {
        const requestId = ++loadRequestIdRef.current;
        setFetching(true);
        setError(null);

        try {
            const response =
                request.type === "all"
                    ? await apiClient.get<Bar[]>("/bars")
                    : await apiClient.get<Bar[]>("/bars/nearby", {
                        params: {
                            lat: request.viewport.center.lat,
                            lng: request.viewport.center.lng,
                            radius: request.viewport.radiusKm,
                        },
                    });

            if (requestId !== loadRequestIdRef.current) {
                return;
            }
            setBars(response.data);
        } catch {
            if (requestId !== loadRequestIdRef.current) {
                return;
            }
            setError("Nie udało się pobrać barów.");
        } finally {
            if (requestId === loadRequestIdRef.current) {
                setFetching(false);
            }
        }
    }, []);

    const handleRefresh = useCallback(() => {
        if (searchMode === "all") {
            void loadBars({type: "all"});
            return;
        }
        if (!mapViewport) {
            return;
        }
        void loadBars({type: "nearby", viewport: mapViewport});
    }, [loadBars, mapViewport, searchMode]);

    const handleViewportChange = useCallback((viewport: MapViewport) => {
        setMapViewport(viewport);
    }, []);

    const handleBarSelect = useCallback(
        (bar: Bar) => {
            setSearchParams({bar: String(bar.id)});
            setMapFocusKey((current) => current + 1);
        },
        [setSearchParams],
    );

    useEffect(() => {
        if (!user) {
            setUserEvents([]);
            return;
        }

        apiClient
            .get<UserEvent[]>("/users/me/events")
            .then((response) => setUserEvents(response.data))
            .catch(() => setUserEvents([]));
    }, [user]);

    useEffect(() => {
        if (!user || registeredEventsByBarId.size === 0) {
            setRegisteredBars([]);
            return;
        }

        const missingBarIds = [...registeredEventsByBarId.keys()].filter(
            (barId) => !bars.some((bar) => bar.id === barId),
        );
        if (missingBarIds.length === 0) {
            setRegisteredBars([]);
            return;
        }

        const requestId = ++registeredBarsRequestIdRef.current;

        Promise.all(
            missingBarIds.map((barId) =>
                apiClient.get<Bar>(`/bars/${barId}`).then((response) => response.data),
            ),
        )
            .then((loadedBars) => {
                if (requestId !== registeredBarsRequestIdRef.current) {
                    return;
                }
                setRegisteredBars(loadedBars);
            })
            .catch(() => {
                if (requestId !== registeredBarsRequestIdRef.current) {
                    return;
                }
                setRegisteredBars([]);
            });
    }, [bars, registeredEventsByBarId, user]);

    useEffect(() => {
        void resolveUserLocation().then((outcome) => {
            if (outcome.kind === "all-bars") {
                setSearchMode("all");
                setLocationNotice(outcome.notice);
                setLocationReady(true);
                return;
            }

            setSearchMode("nearby");
            setUserLocation(outcome.location);
            if (outcome.kind === "fallback") {
                setLocationNotice(outcome.notice);
            }
            setLocationReady(true);
        });
    }, []);

    useEffect(() => {
        if (!locationReady || searchMode !== "all") {
            return;
        }
        void loadBars({type: "all"});
    }, [loadBars, locationReady, searchMode]);

    useEffect(() => {
        if (!locationReady || searchMode !== "nearby" || !mapViewport) {
            return;
        }

        const timer = window.setTimeout(() => {
            void loadBars({type: "nearby", viewport: mapViewport});
        }, VIEWPORT_FETCH_DEBOUNCE_MS);

        return () => window.clearTimeout(timer);
    }, [loadBars, locationReady, searchMode, mapViewport]);

    useEffect(() => {
        if (!selectedBarId) {
            setSelectedBarEvents([]);
            return;
        }

        setEventsFetching(true);
        apiClient
            .get<Event[]>(`/bars/${selectedBarId}/events`)
            .then(async (response) => {
                const withCapacity = await Promise.all(
                    response.data.map(async (event) => {
                        try {
                            const capacityResponse = await apiClient.get<Capacity>(`/events/${event.id}/capacity`);
                            return {...event, capacity: capacityResponse.data};
                        } catch {
                            return event;
                        }
                    }),
                );
                setSelectedBarEvents(withCapacity);
            })
            .catch(() => setSelectedBarEvents([]))
            .finally(() => setEventsFetching(false));
    }, [selectedBarId]);

    const selectedBar = bars.find((bar) => bar.id === selectedBarId) ?? null;
    const canCreateEventForSelectedBar = !!user && !!selectedBar;
    const canRefresh = locationReady && (searchMode === "all" || mapViewport !== null);

    return (
        <main className="map-page">
            <section className="page-header map-page-header">
                <div>
                    <h1>Mapa barów</h1>
                    <p>Przeglądaj bary, odkrywaj eventy i przechodź do szczegółów bezpośrednio z mapy.</p>
                </div>
            </section>

            {locationNotice ? <p className="page-message">{locationNotice}</p> : null}
            {error ? <p className="form-error page-message">{error}</p> : null}

            <div className="map-layout">
                <section className="map-panel">
                    {!locationReady ? <p className="page-message">Ładowanie mapy...</p> : null}
                    <BarMap
                        bars={displayBars}
                        selectedBarId={selectedBarId}
                        userLocation={userLocation}
                        registeredEventsByBarId={user ? registeredEventsByBarId : undefined}
                        mapFocusKey={mapFocusKey}
                        onBarSelect={handleBarSelect}
                        onViewportChange={handleViewportChange}
                    />
                </section>

                <aside className="map-sidebar">
                    {canManageBars ? (
                        <div className="create-event-launcher map-create-bar-launcher">
                            <div>
                                <h2>Dodaj swój lokal</h2>
                                <p>Jako właściciel baru możesz dodać nowy punkt na mapie.</p>
                            </div>
                            <Link className="button-link" to="/admin/bars/new">
                                Dodaj bar
                            </Link>
                        </div>
                    ) : null}

                    <div className="map-sidebar-controls">
                        <p className="map-radius-info">
                            Promień wyszukiwania:{" "}
                            <strong>{mapViewport ? `${mapViewport.radiusKm} km` : "—"}</strong>
                            {mapViewport ? ` (zoom ${mapViewport.zoom})` : null}
                        </p>
                        <button
                            type="button"
                            className="button-secondary"
                            onClick={handleRefresh}
                            disabled={fetching || !canRefresh}
                        >
                            Odśwież
                        </button>
                    </div>

                    <h2>Bary w pobliżu</h2>
                    <NearbyBarsList
                        bars={bars}
                        selectedBarId={selectedBarId}
                        userLocation={userLocation}
                        onSelect={handleBarSelect}
                        emptyMessage={fetching ? "Ładowanie..." : "Brak barów w tym obszarze."}
                    />

                    {selectedBar ? (
                        <section className="map-selected-bar">
                            <div className="map-selected-bar-header">
                                <h2>{selectedBar.name}</h2>
                                <Link to={`/bars/${selectedBar.id}`}>Szczegóły baru</Link>
                            </div>
                            <p className="bar-address">{selectedBar.address}</p>
                            <div className="event-actions">
                                <Link className="button-link" to={`/bars/${selectedBar.id}/events`}>
                                    Wszystkie eventy
                                </Link>
                                {canCreateEventForSelectedBar ? (
                                    <Link className="button-link secondary" to={`/bars/${selectedBar.id}/events/new`}>
                                        + Dodaj event
                                    </Link>
                                ) : null}
                            </div>

                            {eventsFetching ? <p className="page-message">Ładowanie eventów...</p> : null}
                            {!eventsFetching ? (
                                <EventList
                                    events={selectedBarEvents}
                                    isLoggedIn={!!user}
                                    emptyMessage="Ten bar nie ma jeszcze eventów."
                                />
                            ) : null}
                        </section>
                    ) : null}
                </aside>
            </div>
        </main>
    );
}

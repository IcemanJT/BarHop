import {useCallback, useEffect, useMemo, useRef, type RefObject} from "react";
import {MapContainer, TileLayer, Marker, Popup, useMap, useMapEvents} from "react-leaflet";
import type {LatLngExpression} from "leaflet";
import "leaflet/dist/leaflet.css";
import {BarMarker} from "./BarMarker";
import {
    DEFAULT_MAP_CENTER,
    barsWithCoordinates,
    type BarWithCoordinates,
} from "../utils/barCoordinates";
import {userLocationIcon} from "../utils/leafletIcons";
import {
    createMapViewport,
    viewportCacheKey,
    type MapViewport,
} from "../utils/mapViewport";
import type {Bar, UserEvent} from "../types/auth";

type BarMapProps = {
    bars: Bar[];
    selectedBarId?: number | null;
    userLocation?: { lat: number; lng: number } | null;
    registeredEventsByBarId?: Map<number, UserEvent[]>;
    mapFocusKey?: number;
    onBarSelect?: (bar: BarWithCoordinates) => void;
    onViewportChange?: (viewport: MapViewport) => void;
    className?: string;
};

function MapViewportTracker({
                                onViewportChange,
                                resetKey,
                            }: {
    onViewportChange: (viewport: MapViewport) => void;
    resetKey: string;
}) {
    const map = useMap();
    const lastViewportKeyRef = useRef<string | null>(null);

    useEffect(() => {
        lastViewportKeyRef.current = null;
    }, [resetKey]);

    const reportViewport = useCallback(() => {
        const size = map.getSize();
        if (size.x === 0 || size.y === 0) {
            return false;
        }

        const center = map.getCenter();
        const bounds = map.getBounds();
        const mapCenter = {lat: center.lat, lng: center.lng};
        const viewport = createMapViewport(
            mapCenter,
            map.getZoom(),
            [
                bounds.getNorthEast(),
                bounds.getNorthWest(),
                bounds.getSouthEast(),
                bounds.getSouthWest(),
            ].map((corner) => ({lat: corner.lat, lng: corner.lng})),
        );

        const viewportKey = viewportCacheKey(viewport);
        if (lastViewportKeyRef.current === viewportKey) {
            return true;
        }

        lastViewportKeyRef.current = viewportKey;
        onViewportChange(viewport);
        return true;
    }, [map, onViewportChange]);

    useMapEvents({
        moveend: reportViewport,
        zoomend: reportViewport,
        resize: reportViewport,
    });

    useEffect(() => {
        let cancelled = false;
        let attempts = 0;

        const tryReport = () => {
            if (cancelled) {
                return;
            }
            if (reportViewport()) {
                return;
            }
            attempts += 1;
            if (attempts < 20) {
                window.setTimeout(tryReport, 100);
            }
        };

        map.whenReady(tryReport);

        return () => {
            cancelled = true;
        };
    }, [map, reportViewport]);

    return null;
}

function PreventRecenterOnInteraction({
                                          userHasMovedMapRef,
                                      }: {
    userHasMovedMapRef: RefObject<boolean>;
}) {
    useMapEvents({
        dragstart: () => {
            userHasMovedMapRef.current = true;
        },
        zoomstart: () => {
            userHasMovedMapRef.current = true;
        },
    });

    return null;
}

function FlyToBarController({
                                bar,
                                focusKey,
                            }: {
    bar: BarWithCoordinates | null;
    focusKey: number;
}) {
    const map = useMap();
    const lastFocusKeyRef = useRef(0);

    useEffect(() => {
        if (!bar || focusKey === 0 || lastFocusKeyRef.current === focusKey) {
            return;
        }

        lastFocusKeyRef.current = focusKey;
        map.flyTo([bar.lat, bar.lng], 15, {animate: true});
    }, [bar, focusKey, map]);

    return null;
}

function MapViewController({
                               viewKey,
                               center,
                               zoom,
                               userHasMovedMapRef,
                           }: {
    viewKey: string;
    center: LatLngExpression;
    zoom: number;
    userHasMovedMapRef: RefObject<boolean>;
}) {
    const map = useMap();
    const lastViewKeyRef = useRef<string | null>(null);

    useEffect(() => {
        if (userHasMovedMapRef.current) {
            return;
        }
        if (lastViewKeyRef.current === viewKey) {
            return;
        }

        const shouldAnimate = lastViewKeyRef.current !== null;
        lastViewKeyRef.current = viewKey;

        map.setView(center, zoom, {animate: shouldAnimate});
    }, [viewKey, center, zoom, map, userHasMovedMapRef]);

    return null;
}

export function BarMap({
                           bars,
                           selectedBarId,
                           userLocation,
                           registeredEventsByBarId,
                           mapFocusKey = 0,
                           onBarSelect,
                           onViewportChange,
                           className,
                       }: BarMapProps) {
    const userHasMovedMapRef = useRef(false);
    const locatedBars = useMemo(() => barsWithCoordinates(bars), [bars]);
    const selectedBar = locatedBars.find((bar) => bar.id === selectedBarId) ?? null;

    const viewKey = userLocation
        ? `user:${userLocation.lat},${userLocation.lng}`
        : "default";

    const center = useMemo<LatLngExpression>(() => {
        if (userLocation) {
            return [userLocation.lat, userLocation.lng];
        }
        return [DEFAULT_MAP_CENTER.lat, DEFAULT_MAP_CENTER.lng];
    }, [userLocation]);

    const zoom = userLocation ? 13 : 12;
    const initialCenter = useMemo<LatLngExpression>(
        () => [DEFAULT_MAP_CENTER.lat, DEFAULT_MAP_CENTER.lng],
        [],
    );
    const initialZoom = 12;

    return (
        <div className={className ? `bar-map-shell ${className}` : "bar-map-shell"}>
            <MapContainer center={initialCenter} zoom={initialZoom} className="bar-map" scrollWheelZoom>
                <TileLayer
                    attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
                    url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
                />
                <PreventRecenterOnInteraction userHasMovedMapRef={userHasMovedMapRef}/>
                <MapViewController
                    viewKey={viewKey}
                    center={center}
                    zoom={zoom}
                    userHasMovedMapRef={userHasMovedMapRef}
                />
                <FlyToBarController bar={selectedBar} focusKey={mapFocusKey}/>
                {onViewportChange ? (
                    <MapViewportTracker onViewportChange={onViewportChange} resetKey={viewKey}/>
                ) : null}
                {userLocation ? (
                    <Marker position={[userLocation.lat, userLocation.lng]} icon={userLocationIcon}>
                        <Popup>Twoja lokalizacja</Popup>
                    </Marker>
                ) : null}
                {locatedBars.map((bar) => (
                    <BarMarker
                        key={bar.id}
                        bar={bar}
                        selected={bar.id === selectedBarId}
                        registeredEvents={registeredEventsByBarId?.get(bar.id)}
                        onSelect={onBarSelect}
                    />
                ))}
            </MapContainer>
            {registeredEventsByBarId && registeredEventsByBarId.size > 0 ? (
                <div className="bar-map-legend" aria-label="Legenda mapy">
                    <span className="bar-map-legend-item">
                        <span className="bar-map-legend-pin registered" aria-hidden="true"/>
                        Twój zapis na event
                    </span>
                </div>
            ) : null}
            {locatedBars.length === 0 ? (
                <p className="bar-map-empty">Brak barów z lokalizacją do wyświetlenia na mapie.</p>
            ) : null}
        </div>
    );
}

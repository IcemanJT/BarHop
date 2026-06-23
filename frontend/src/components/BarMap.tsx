import {useCallback, useEffect, useMemo, useRef} from "react";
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
import type {Bar} from "../types/auth";

type BarMapProps = {
    bars: Bar[];
    selectedBarId?: number | null;
    userLocation?: { lat: number; lng: number } | null;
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

function MapViewController({
                               viewKey,
                               center,
                               zoom,
                           }: {
    viewKey: string;
    center: LatLngExpression;
    zoom: number;
}) {
    const map = useMap();
    const lastViewKeyRef = useRef<string | null>(null);

    useEffect(() => {
        if (lastViewKeyRef.current === viewKey) {
            return;
        }

        const shouldAnimate = lastViewKeyRef.current !== null;
        lastViewKeyRef.current = viewKey;

        if (viewKey.startsWith("bar:")) {
            map.flyTo(center, zoom, {animate: shouldAnimate});
            return;
        }

        map.setView(center, zoom, {animate: shouldAnimate});
    }, [viewKey, center, zoom, map]);

    return null;
}

export function BarMap({
                           bars,
                           selectedBarId,
                           userLocation,
                           onBarSelect,
                           onViewportChange,
                           className,
                       }: BarMapProps) {
    const locatedBars = useMemo(() => barsWithCoordinates(bars), [bars]);
    const selectedBar = locatedBars.find((bar) => bar.id === selectedBarId) ?? null;

    const viewKey = selectedBar
        ? `bar:${selectedBar.id}`
        : userLocation
            ? `user:${userLocation.lat},${userLocation.lng}`
            : "default";

    const center = useMemo<LatLngExpression>(() => {
        if (selectedBar) {
            return [selectedBar.lat, selectedBar.lng];
        }
        if (userLocation) {
            return [userLocation.lat, userLocation.lng];
        }
        return [DEFAULT_MAP_CENTER.lat, DEFAULT_MAP_CENTER.lng];
    }, [selectedBar, userLocation]);

    const zoom = selectedBar ? 15 : userLocation ? 13 : 12;

    return (
        <div className={className ? `bar-map-shell ${className}` : "bar-map-shell"}>
            <MapContainer center={center} zoom={zoom} className="bar-map" scrollWheelZoom>
                <TileLayer
                    attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
                    url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
                />
                <MapViewController viewKey={viewKey} center={center} zoom={zoom}/>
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
                        onSelect={onBarSelect}
                    />
                ))}
            </MapContainer>
            {locatedBars.length === 0 ? (
                <p className="bar-map-empty">Brak barów z lokalizacją do wyświetlenia na mapie.</p>
            ) : null}
        </div>
    );
}

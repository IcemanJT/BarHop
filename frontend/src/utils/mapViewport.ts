import {haversineKm} from "./barCoordinates";

export type LatLng = { lat: number; lng: number };

export type MapViewport = {
    center: LatLng;
    zoom: number;
    radiusKm: number;
};

const MIN_RADIUS_KM = 0.5;
const RADIUS_PADDING_FACTOR = 1.05;

function clampRadiusKm(radiusKm: number): number {
    const clamped = Math.max(MIN_RADIUS_KM, radiusKm);
    return Math.round(clamped * 10) / 10;
}

export function radiusKmCoveringBounds(center: LatLng, corners: LatLng[]): number {
    if (corners.length === 0) {
        return MIN_RADIUS_KM;
    }

    const farthestKm = Math.max(
        ...corners.map((corner) => haversineKm(center.lat, center.lng, corner.lat, corner.lng)),
    );
    return clampRadiusKm(farthestKm * RADIUS_PADDING_FACTOR);
}

export function createMapViewport(center: LatLng, zoom: number, corners: LatLng[]): MapViewport {
    return {
        center,
        zoom,
        radiusKm: radiusKmCoveringBounds(center, corners),
    };
}

export function viewportCacheKey(viewport: MapViewport): string {
    return `${viewport.center.lat.toFixed(5)}:${viewport.center.lng.toFixed(5)}:${viewport.zoom}:${viewport.radiusKm}`;
}

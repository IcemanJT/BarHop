import type {Bar} from "../types/auth";

export type BarWithCoordinates = Bar & { lat: number; lng: number };

export const DEFAULT_MAP_CENTER = {lat: 50.0614, lng: 19.9366};

export function parseBarCoordinates(bar: Bar): { lat: number; lng: number } | null {
    if (bar.latitude == null || bar.longitude == null) {
        return null;
    }
    const lat = Number(bar.latitude);
    const lng = Number(bar.longitude);
    if (!Number.isFinite(lat) || !Number.isFinite(lng)) {
        return null;
    }
    return {lat, lng};
}

export function barsWithCoordinates(bars: Bar[]): BarWithCoordinates[] {
    return bars.flatMap((bar) => {
        const coords = parseBarCoordinates(bar);
        return coords ? [{...bar, ...coords}] : [];
    });
}

export function haversineKm(lat1: number, lng1: number, lat2: number, lng2: number): number {
    const toRad = (value: number) => (value * Math.PI) / 180;
    const earthRadiusKm = 6371;
    const dLat = toRad(lat2 - lat1);
    const dLng = toRad(lng2 - lng1);
    const a =
        Math.sin(dLat / 2) ** 2 +
        Math.cos(toRad(lat1)) * Math.cos(toRad(lat2)) * Math.sin(dLng / 2) ** 2;
    return earthRadiusKm * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
}

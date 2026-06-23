import {Link} from "react-router-dom";
import type {Bar} from "../types/auth";
import {haversineKm, parseBarCoordinates} from "../utils/barCoordinates";
import {formatOpeningHours, hasOpeningHours} from "../utils/barOpeningHours";

type NearbyBarsListProps = {
    bars: Bar[];
    selectedBarId?: number | null;
    userLocation?: { lat: number; lng: number } | null;
    onSelect?: (bar: Bar) => void;
    emptyMessage?: string;
};

type BarListItem = Bar & { distanceKm?: number };

function withDistance(bars: Bar[], userLocation?: { lat: number; lng: number } | null): BarListItem[] {
    if (!userLocation) {
        return bars.map((bar) => ({...bar}));
    }
    return bars
        .map((bar): BarListItem => {
            const coords = parseBarCoordinates(bar);
            if (!coords) {
                return {...bar};
            }
            return {
                ...bar,
                distanceKm: haversineKm(userLocation.lat, userLocation.lng, coords.lat, coords.lng),
            };
        })
        .sort((left, right) => {
            if (left.distanceKm == null && right.distanceKm == null) {
                return left.name.localeCompare(right.name, "pl");
            }
            if (left.distanceKm == null) {
                return 1;
            }
            if (right.distanceKm == null) {
                return -1;
            }
            return left.distanceKm - right.distanceKm;
        });
}

export function NearbyBarsList({
                                   bars,
                                   selectedBarId,
                                   userLocation,
                                   onSelect,
                                   emptyMessage = "Brak barów w pobliżu.",
                               }: NearbyBarsListProps) {
    const items = withDistance(bars, userLocation);

    if (items.length === 0) {
        return <p className="page-message nearby-bars-empty">{emptyMessage}</p>;
    }

    return (
        <ul className="nearby-bars-list">
            {items.map((bar) => (
                <li key={bar.id}>
                    <button
                        type="button"
                        className={selectedBarId === bar.id ? "nearby-bar-item selected" : "nearby-bar-item"}
                        onClick={() => onSelect?.(bar)}
                    >
                        <div className="nearby-bar-item-head">
                            <strong>{bar.name}</strong>
                            {bar.distanceKm != null ? (
                                <span className="badge">{bar.distanceKm.toFixed(1)} km</span>
                            ) : null}
                        </div>
                        <p className="bar-address">{bar.address}</p>
                        {hasOpeningHours(bar.opensAt, bar.closesAt) ? (
                            <span className="badge">{formatOpeningHours(bar.opensAt, bar.closesAt)}</span>
                        ) : null}
                    </button>
                    <div className="nearby-bar-item-links">
                        <Link to={`/bars/${bar.id}`}>Szczegóły</Link>
                        <Link to={`/bars/${bar.id}/events`}>Eventy</Link>
                    </div>
                </li>
            ))}
        </ul>
    );
}

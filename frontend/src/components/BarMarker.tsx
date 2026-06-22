import {Marker, Popup} from "react-leaflet";
import {Link} from "react-router-dom";
import type {BarWithCoordinates} from "../utils/barCoordinates";
import {createBarIcon} from "../utils/leafletIcons";

type BarMarkerProps = {
    bar: BarWithCoordinates;
    selected?: boolean;
    onSelect?: (bar: BarWithCoordinates) => void;
};

export function BarMarker({bar, selected, onSelect}: BarMarkerProps) {
    return (
        <Marker
            position={[bar.lat, bar.lng]}
            icon={createBarIcon(selected)}
            eventHandlers={{
                click: () => onSelect?.(bar),
            }}
        >
            <Popup>
                <div className="bar-marker-popup">
                    <strong>{bar.name}</strong>
                    <p>{bar.address}</p>
                    <div className="bar-marker-popup-actions">
                        <Link to={`/bars/${bar.id}`}>Szczegóły</Link>
                        <Link to={`/bars/${bar.id}/events`}>Eventy</Link>
                    </div>
                </div>
            </Popup>
        </Marker>
    );
}

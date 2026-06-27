import {Marker, Popup} from "react-leaflet";
import {Link} from "react-router-dom";
import type {UserEvent} from "../types/auth";
import type {BarWithCoordinates} from "../utils/barCoordinates";
import {createBarIcon} from "../utils/leafletIcons";

type BarMarkerProps = {
    bar: BarWithCoordinates;
    selected?: boolean;
    registeredEvents?: UserEvent[];
    onSelect?: (bar: BarWithCoordinates) => void;
};

const eventDateFormatter = new Intl.DateTimeFormat("pl-PL", {
    dateStyle: "medium",
    timeStyle: "short",
});

export function BarMarker({bar, selected, registeredEvents, onSelect}: BarMarkerProps) {
    const registered = !selected && (registeredEvents?.length ?? 0) > 0;

    return (
        <Marker
            position={[bar.lat, bar.lng]}
            icon={createBarIcon({selected, registered})}
            zIndexOffset={selected ? 200 : registered ? 100 : 0}
            eventHandlers={{
                click: () => onSelect?.(bar),
            }}
        >
            <Popup>
                <div className="bar-marker-popup">
                    <strong>{bar.name}</strong>
                    <p>{bar.address}</p>
                    {registeredEvents && registeredEvents.length > 0 ? (
                        <div className="bar-marker-registered-events">
                            <p className="bar-marker-registered-label">Twoje nadchodzące eventy:</p>
                            <ul>
                                {registeredEvents.map((event) => (
                                    <li key={event.eventId}>
                                        <Link to={`/events/${event.eventId}`}>{event.title}</Link>
                                        <span>
                                            {" "}
                                            ({eventDateFormatter.format(new Date(event.startTime))})
                                        </span>
                                    </li>
                                ))}
                            </ul>
                        </div>
                    ) : null}
                    <div className="bar-marker-popup-actions">
                        <Link to={`/bars/${bar.id}`}>Szczegóły</Link>
                        <Link to={`/bars/${bar.id}/events`}>Eventy</Link>
                    </div>
                </div>
            </Popup>
        </Marker>
    );
}

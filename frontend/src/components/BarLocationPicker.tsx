import {useEffect} from "react";
import {MapContainer, Marker, TileLayer, useMap, useMapEvents} from "react-leaflet";
import type {LatLngExpression} from "leaflet";
import "leaflet/dist/leaflet.css";
import {DEFAULT_MAP_CENTER} from "../utils/barCoordinates";
import {createBarIcon} from "../utils/leafletIcons";

type BarLocation = {
    lat: number;
    lng: number;
};

type BarLocationPickerProps = {
    location: BarLocation | null;
    onLocationChange: (location: BarLocation) => void;
};

function MapViewport({center, zoom}: { center: LatLngExpression; zoom: number }) {
    const map = useMap();

    useEffect(() => {
        map.setView(center, zoom, {animate: true});
    }, [center, map, zoom]);

    return null;
}

function MapClickHandler({onLocationChange}: { onLocationChange: (location: BarLocation) => void }) {
    useMapEvents({
        click(event) {
            onLocationChange({
                lat: event.latlng.lat,
                lng: event.latlng.lng,
            });
        },
    });

    return null;
}

export function BarLocationPicker({location, onLocationChange}: BarLocationPickerProps) {
    const center: LatLngExpression = location
        ? [location.lat, location.lng]
        : [DEFAULT_MAP_CENTER.lat, DEFAULT_MAP_CENTER.lng];
    const zoom = location ? 16 : 12;

    return (
        <div className="bar-location-picker">
            <p className="bar-location-picker-hint">
                {location
                    ? "Przeciągnij pinezkę lub kliknij mapę, aby doprecyzować lokalizację baru."
                    : "Ustaw lokalizację z adresu, a następnie doprecyzuj ją na mapie."}
            </p>
            <MapContainer center={center} zoom={zoom} className="bar-location-map" scrollWheelZoom>
                <TileLayer
                    attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
                    url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
                />
                <MapViewport center={center} zoom={zoom}/>
                <MapClickHandler onLocationChange={onLocationChange}/>
                {location ? (
                    <Marker
                        position={[location.lat, location.lng]}
                        icon={createBarIcon(true)}
                        draggable
                        eventHandlers={{
                            dragend: (event) => {
                                const marker = event.target;
                                const {lat, lng} = marker.getLatLng();
                                onLocationChange({lat, lng});
                            },
                        }}
                    />
                ) : null}
            </MapContainer>
        </div>
    );
}

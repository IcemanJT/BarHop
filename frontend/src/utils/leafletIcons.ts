import L from "leaflet";

const barIconHtml = (selected: boolean) =>
    `<span class="bar-map-pin${selected ? " selected" : ""}"></span>`;

export function createBarIcon(selected = false) {
    return L.divIcon({
        className: "bar-map-marker",
        html: barIconHtml(selected),
        iconSize: [28, 28],
        iconAnchor: [14, 28],
        popupAnchor: [0, -24],
    });
}

export const userLocationIcon = L.divIcon({
    className: "user-location-marker",
    html: '<span class="user-map-pin"></span>',
    iconSize: [16, 16],
    iconAnchor: [8, 8],
});

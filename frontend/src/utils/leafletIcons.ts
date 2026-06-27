import L from "leaflet";

type BarIconOptions = {
    selected?: boolean;
    registered?: boolean;
};

const barIconHtml = ({selected = false, registered = false}: BarIconOptions) => {
    const classes = ["bar-map-pin"];
    if (selected) {
        classes.push("selected");
    } else if (registered) {
        classes.push("registered");
    }
    return `<span class="${classes.join(" ")}"></span>`;
};

export function createBarIcon(options: BarIconOptions | boolean = {}) {
    const normalized = typeof options === "boolean" ? {selected: options} : options;

    return L.divIcon({
        className: "bar-map-marker",
        html: barIconHtml(normalized),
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

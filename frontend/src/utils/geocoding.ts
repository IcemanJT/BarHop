export type GeocodedLocation = {
    lat: number;
    lng: number;
    displayName: string;
};

type NominatimResult = {
    lat: string;
    lon: string;
    display_name: string;
};

export async function geocodeAddress(address: string): Promise<GeocodedLocation | null> {
    const query = address.trim();
    if (!query) {
        return null;
    }

    const params = new URLSearchParams({
        q: query,
        format: "json",
        limit: "1",
        addressdetails: "0",
    });

    const response = await fetch(`https://nominatim.openstreetmap.org/search?${params}`, {
        headers: {
            Accept: "application/json",
            "Accept-Language": "pl",
        },
    });

    if (!response.ok) {
        throw new Error("Geocoding request failed");
    }

    const results = (await response.json()) as NominatimResult[];
    const match = results[0];
    if (!match) {
        return null;
    }

    const lat = Number(match.lat);
    const lng = Number(match.lon);
    if (!Number.isFinite(lat) || !Number.isFinite(lng)) {
        return null;
    }

    return {
        lat,
        lng,
        displayName: match.display_name,
    };
}

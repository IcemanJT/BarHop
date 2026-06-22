import {DEFAULT_MAP_CENTER} from "./barCoordinates";

export type UserLocation = {
    lat: number;
    lng: number;
};

export type GeolocationOutcome =
    | { kind: "user"; location: UserLocation }
    | { kind: "fallback"; location: UserLocation; notice: string }
    | { kind: "all-bars"; notice: string };

type PositionOptions = {
    enableHighAccuracy?: boolean;
    maximumAge?: number;
    timeout?: number;
};

function getCurrentPosition(options: PositionOptions): Promise<GeolocationPosition> {
    return new Promise((resolve, reject) => {
        navigator.geolocation.getCurrentPosition(resolve, reject, options);
    });
}

function toLocation(position: GeolocationPosition): UserLocation {
    return {
        lat: position.coords.latitude,
        lng: position.coords.longitude,
    };
}

function noticeForError(error: GeolocationPositionError): string {
    switch (error.code) {
        case error.PERMISSION_DENIED:
            return "Brak dostępu do lokalizacji — centruję mapę na Krakowie. Zezwól na lokalizację w ustawieniach przeglądarki, aby wyszukiwać bary w pobliżu.";
        case error.POSITION_UNAVAILABLE:
            return "Lokalizacja jest niedostępna — centruję mapę na Krakowie.";
        case error.TIMEOUT:
            return "Przekroczono czas oczekiwania na lokalizację — centruję mapę na Krakowie.";
        default:
            return "Nie udało się ustalić lokalizacji — centruję mapę na Krakowie.";
    }
}

async function readPermissionState(): Promise<PermissionState | null> {
    if (!navigator.permissions) {
        return null;
    }
    try {
        const status = await navigator.permissions.query({name: "geolocation"});
        return status.state;
    } catch {
        return null;
    }
}

export async function resolveUserLocation(): Promise<GeolocationOutcome> {
    if (!navigator.geolocation) {
        return {
            kind: "all-bars",
            notice: "Przeglądarka nie udostępnia lokalizacji — pokazuję wszystkie bary.",
        };
    }

    if (!window.isSecureContext) {
        return {
            kind: "fallback",
            location: DEFAULT_MAP_CENTER,
            notice: "Lokalizacja wymaga HTTPS — centruję mapę na Krakowie.",
        };
    }

    const permission = await readPermissionState();
    if (permission === "denied") {
        return {
            kind: "fallback",
            location: DEFAULT_MAP_CENTER,
            notice: noticeForError({code: 1} as GeolocationPositionError),
        };
    }

    const attempts: PositionOptions[] = [
        {enableHighAccuracy: false, maximumAge: 120_000, timeout: 8_000},
        {enableHighAccuracy: true, maximumAge: 60_000, timeout: 15_000},
    ];

    let lastError: GeolocationPositionError | null = null;
    for (const options of attempts) {
        try {
            const position = await getCurrentPosition(options);
            return {kind: "user", location: toLocation(position)};
        } catch (error) {
            lastError = error as GeolocationPositionError;
            if (lastError.code === lastError.PERMISSION_DENIED) {
                break;
            }
        }
    }

    return {
        kind: "fallback",
        location: DEFAULT_MAP_CENTER,
        notice: noticeForError(lastError ?? ({code: 2} as GeolocationPositionError)),
    };
}

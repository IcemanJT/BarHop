import type {FormEvent} from "react";
import {useState} from "react";
import {BarLocationPicker} from "./BarLocationPicker";
import {TimePicker} from "./TimePicker";
import type {Bar, BarFormValues} from "../types/auth";
import {geocodeAddress} from "../utils/geocoding";
import {toTimeInputValue} from "../utils/barOpeningHours";

const DEFAULT_VALUES: BarFormValues = {
    name: "",
    description: "",
    address: "",
    latitude: "",
    longitude: "",
    opensAt: "",
    closesAt: "",
};

function barToFormValues(bar: Bar): BarFormValues {
    return {
        name: bar.name,
        description: bar.description ?? "",
        address: bar.address,
        latitude: bar.latitude != null ? String(bar.latitude) : "",
        longitude: bar.longitude != null ? String(bar.longitude) : "",
        opensAt: toTimeInputValue(bar.opensAt),
        closesAt: toTimeInputValue(bar.closesAt),
    };
}

function parseLocation(values: BarFormValues): { lat: number; lng: number } | null {
    if (!values.latitude.trim() || !values.longitude.trim()) {
        return null;
    }
    const lat = Number(values.latitude);
    const lng = Number(values.longitude);
    if (!Number.isFinite(lat) || !Number.isFinite(lng)) {
        return null;
    }
    return {lat, lng};
}

type BarFormProps = {
    initialBar?: Bar;
    submitting?: boolean;
    submitLabel?: string;
    onSubmit: (values: BarFormValues) => void;
    onCancel?: () => void;
};

export function BarForm({
                            initialBar,
                            submitting,
                            submitLabel = "Zapisz bar",
                            onSubmit,
                            onCancel,
                        }: BarFormProps) {
    const [values, setValues] = useState<BarFormValues>(
        initialBar ? barToFormValues(initialBar) : DEFAULT_VALUES,
    );
    const [validationError, setValidationError] = useState<string | null>(null);
    const [geocoding, setGeocoding] = useState(false);
    const [geocodeNotice, setGeocodeNotice] = useState<string | null>(null);
    const [mapRecenterKey, setMapRecenterKey] = useState(0);

    const location = parseLocation(values);

    const handleField = <K extends keyof BarFormValues>(key: K, fieldValue: BarFormValues[K]) => {
        setValues((current) => ({...current, [key]: fieldValue}));
        if (key === "address") {
            setGeocodeNotice(null);
        }
    };

    const setLocation = (nextLocation: { lat: number; lng: number }) => {
        setValues((current) => ({
            ...current,
            latitude: String(nextLocation.lat),
            longitude: String(nextLocation.lng),
        }));
    };

    const resolveLocationFromAddress = async (address: string) => {
        setGeocoding(true);
        setValidationError(null);
        setGeocodeNotice(null);

        try {
            const result = await geocodeAddress(address);
            if (!result) {
                setGeocodeNotice("Nie znaleziono lokalizacji dla podanego adresu. Ustaw pinezkę ręcznie na mapie.");
                return null;
            }
            setLocation({lat: result.lat, lng: result.lng});
            setMapRecenterKey((current) => current + 1);
            setGeocodeNotice(`Znaleziono: ${result.displayName}`);
            return result;
        } catch {
            setGeocodeNotice("Nie udało się przetworzyć adresu. Ustaw pinezkę ręcznie na mapie.");
            return null;
        } finally {
            setGeocoding(false);
        }
    };

    const handleGeocodeClick = () => {
        if (!values.address.trim()) {
            setValidationError("Podaj adres, zanim ustawisz lokalizację.");
            return;
        }
        void resolveLocationFromAddress(values.address.trim());
    };

    const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
        event.preventDefault();
        setValidationError(null);

        if (!values.name.trim()) {
            setValidationError("Nazwa jest wymagana.");
            return;
        }
        if (!values.address.trim()) {
            setValidationError("Adres jest wymagany.");
            return;
        }

        let resolvedLocation = parseLocation(values);
        if (!resolvedLocation) {
            const geocoded = await resolveLocationFromAddress(values.address.trim());
            if (!geocoded) {
                setValidationError("Ustaw lokalizację baru na podstawie adresu lub pinezki na mapie.");
                return;
            }
            resolvedLocation = {lat: geocoded.lat, lng: geocoded.lng};
        }

        const latitude = resolvedLocation.lat;
        const longitude = resolvedLocation.lng;
        if (latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180) {
            setValidationError("Lokalizacja baru jest nieprawidłowa.");
            return;
        }

        const hasOpensAt = Boolean(values.opensAt);
        const hasClosesAt = Boolean(values.closesAt);
        if (hasOpensAt !== hasClosesAt) {
            setValidationError("Podaj zarówno godzinę otwarcia, jak i zamknięcia.");
            return;
        }

        onSubmit({
            ...values,
            latitude: String(latitude),
            longitude: String(longitude),
        });
    };

    return (
        <form className="form bar-form" onSubmit={handleSubmit}>
            <label>
                Nazwa
                <input
                    required
                    maxLength={150}
                    value={values.name}
                    onChange={(event) => handleField("name", event.target.value)}
                />
            </label>
            <label>
                Adres
                <input
                    required
                    maxLength={255}
                    placeholder="np. Kraków, Rynek Główny 1"
                    value={values.address}
                    onChange={(event) => handleField("address", event.target.value)}
                />
            </label>
            <div className="bar-form-location-actions">
                <button
                    type="button"
                    className="button-secondary"
                    onClick={handleGeocodeClick}
                    disabled={geocoding || submitting}
                >
                    {geocoding ? "Szukam lokalizacji..." : "Ustaw lokalizację z adresu"}
                </button>
                {location ? (
                    <span className="bar-form-coordinates">
            {location.lat.toFixed(5)}, {location.lng.toFixed(5)}
          </span>
                ) : null}
            </div>
            {geocodeNotice ? <p className="page-message bar-form-geocode-notice">{geocodeNotice}</p> : null}

            <BarLocationPicker
                location={location}
                onLocationChange={setLocation}
                recenterKey={mapRecenterKey}
            />

            <label>
                Opis
                <textarea
                    rows={4}
                    value={values.description}
                    onChange={(event) => handleField("description", event.target.value)}
                />
            </label>
            <div className="form-row">
                <label>
                    Otwarcie
                    <TimePicker
                        value={values.opensAt}
                        disabled={submitting || geocoding}
                        onChange={(nextValue) => handleField("opensAt", nextValue)}
                    />
                </label>
                <label>
                    Zamknięcie
                    <TimePicker
                        value={values.closesAt}
                        disabled={submitting || geocoding}
                        onChange={(nextValue) => handleField("closesAt", nextValue)}
                    />
                </label>
            </div>

            {validationError ? <p className="form-error">{validationError}</p> : null}

            <div className="event-actions">
                <button type="submit" disabled={submitting || geocoding}>
                    {submitLabel}
                </button>
                {onCancel ? (
                    <button
                        type="button"
                        className="button-secondary"
                        onClick={onCancel}
                        disabled={submitting || geocoding}
                    >
                        Anuluj
                    </button>
                ) : null}
            </div>
        </form>
    );
}

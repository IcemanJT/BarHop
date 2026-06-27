/** Converts API time (HH:mm:ss) to value for time inputs (HH:mm). */
export function toTimeInputValue(time: string | null | undefined): string {
    if (!time) {
        return "";
    }
    return time.slice(0, 5);
}

export type TimeParts = {
    hour: string;
    minute: string;
};

export function parseTimeParts(value: string): TimeParts {
    const match = /^(\d{2}):(\d{2})$/.exec(value);
    if (!match) {
        return {hour: "", minute: ""};
    }
    return {hour: match[1], minute: match[2]};
}

export function formatTimeParts(hour: string, minute: string): string {
    if (!hour || !minute) {
        return "";
    }
    return `${hour}:${minute}`;
}

const HOUR_OPTIONS = Array.from({length: 24}, (_, hour) => String(hour).padStart(2, "0"));
const MINUTE_OPTIONS = Array.from({length: 60}, (_, minute) => String(minute).padStart(2, "0"));

export const TIME_PICKER_HOURS = HOUR_OPTIONS;
export const TIME_PICKER_MINUTES = MINUTE_OPTIONS;

/** Formats a time string as HH:mm for display. */
export function formatTimeLabel(time: string): string {
    return toTimeInputValue(time);
}

export function formatOpeningHours(
    opensAt: string | null | undefined,
    closesAt: string | null | undefined,
): string | null {
    if (!opensAt || !closesAt) {
        return null;
    }
    return `${formatTimeLabel(opensAt)}–${formatTimeLabel(closesAt)}`;
}

export function hasOpeningHours(
    opensAt: string | null | undefined,
    closesAt: string | null | undefined,
): boolean {
    return Boolean(opensAt && closesAt);
}

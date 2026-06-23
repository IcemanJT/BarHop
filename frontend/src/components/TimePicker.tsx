import {
    formatTimeParts,
    parseTimeParts,
    TIME_PICKER_HOURS,
    TIME_PICKER_MINUTES,
} from "../utils/barOpeningHours";

type TimePickerProps = {
    value: string;
    onChange: (value: string) => void;
    disabled?: boolean;
    id?: string;
};

export function TimePicker({value, onChange, disabled, id}: TimePickerProps) {
    const {hour, minute} = parseTimeParts(value);

    const handleHourChange = (nextHour: string) => {
        if (!nextHour) {
            onChange("");
            return;
        }
        onChange(formatTimeParts(nextHour, minute || "00"));
    };

    const handleMinuteChange = (nextMinute: string) => {
        if (!nextMinute) {
            onChange("");
            return;
        }
        if (!hour) {
            return;
        }
        onChange(formatTimeParts(hour, nextMinute));
    };

    return (
        <div className="time-picker" id={id}>
            <select
                aria-label="Godzina"
                value={hour}
                disabled={disabled}
                onChange={(event) => handleHourChange(event.target.value)}
            >
                <option value="">--</option>
                {TIME_PICKER_HOURS.map((option) => (
                    <option key={option} value={option}>
                        {option}
                    </option>
                ))}
            </select>
            <span className="time-picker-separator" aria-hidden="true">
                :
            </span>
            <select
                aria-label="Minuta"
                value={minute}
                disabled={disabled || !hour}
                onChange={(event) => handleMinuteChange(event.target.value)}
            >
                <option value="">--</option>
                {TIME_PICKER_MINUTES.map((option) => (
                    <option key={option} value={option}>
                        {option}
                    </option>
                ))}
            </select>
        </div>
    );
}

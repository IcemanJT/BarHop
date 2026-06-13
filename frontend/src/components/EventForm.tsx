import { useState } from "react";
import type { FormEvent } from "react";
import { EVENT_CATEGORIES } from "./EventFilters";

export type EventFormValues = {
  title: string;
  description: string;
  startTime: string;
  endTime: string;
  category: string;
  maxParticipants: number;
};

const DEFAULT_VALUES: EventFormValues = {
  title: "",
  description: "",
  startTime: "",
  endTime: "",
  category: "",
  maxParticipants: 10,
};

const formatCategory = (category: string) => category.replace(/_/g, " ");

type EventFormProps = {
  initialValues?: Partial<EventFormValues>;
  submitting?: boolean;
  submitLabel?: string;
  onSubmit: (values: EventFormValues) => void;
  onCancel?: () => void;
};

export function EventForm({
  initialValues,
  submitting,
  submitLabel = "Utwórz event",
  onSubmit,
  onCancel,
}: EventFormProps) {
  const [values, setValues] = useState<EventFormValues>({ ...DEFAULT_VALUES, ...initialValues });
  const [validationError, setValidationError] = useState<string | null>(null);

  const handleField = <K extends keyof EventFormValues>(key: K, fieldValue: EventFormValues[K]) => {
    setValues((current) => ({ ...current, [key]: fieldValue }));
  };

  const handleSubmit = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    setValidationError(null);

    if (!values.title.trim()) {
      setValidationError("Tytuł jest wymagany.");
      return;
    }
    if (!values.startTime || !values.endTime) {
      setValidationError("Podaj datę rozpoczęcia i zakończenia.");
      return;
    }
    if (new Date(values.startTime).getTime() <= Date.now()) {
      setValidationError("Początek eventu musi być w przyszłości.");
      return;
    }
    if (new Date(values.endTime).getTime() <= new Date(values.startTime).getTime()) {
      setValidationError("Koniec eventu musi być po jego rozpoczęciu.");
      return;
    }
    if (!values.maxParticipants || values.maxParticipants < 1) {
      setValidationError("Limit uczestników musi być co najmniej 1.");
      return;
    }

    onSubmit(values);
  };

  return (
    <form className="form event-form" onSubmit={handleSubmit}>
      <label>
        Tytuł
        <input
          required
          maxLength={150}
          value={values.title}
          onChange={(event) => handleField("title", event.target.value)}
        />
      </label>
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
          Początek
          <input
            type="datetime-local"
            required
            value={values.startTime}
            onChange={(event) => handleField("startTime", event.target.value)}
          />
        </label>
        <label>
          Koniec
          <input
            type="datetime-local"
            required
            value={values.endTime}
            onChange={(event) => handleField("endTime", event.target.value)}
          />
        </label>
      </div>
      <div className="form-row">
        <label>
          Kategoria
          <select
            value={values.category}
            onChange={(event) => handleField("category", event.target.value)}
          >
            <option value="">Bez kategorii</option>
            {EVENT_CATEGORIES.map((category) => (
              <option key={category} value={category}>
                {formatCategory(category)}
              </option>
            ))}
          </select>
        </label>
        <label>
          Limit uczestników
          <input
            type="number"
            min={1}
            required
            value={values.maxParticipants}
            onChange={(event) => handleField("maxParticipants", Number(event.target.value))}
          />
        </label>
      </div>

      {validationError ? <p className="form-error">{validationError}</p> : null}

      <div className="event-actions">
        <button type="submit" disabled={submitting}>
          {submitLabel}
        </button>
        {onCancel ? (
          <button
            type="button"
            className="button-secondary"
            onClick={onCancel}
            disabled={submitting}
          >
            Anuluj
          </button>
        ) : null}
      </div>
    </form>
  );
}

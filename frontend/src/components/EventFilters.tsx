import { useEffect, useState } from "react";
import { apiClient } from "../api/apiClient";
import type { Bar } from "../types/auth";

export const EVENT_CATEGORIES = [
  "QUIZ_NIGHT",
  "KARAOKE",
  "BOARD_GAMES",
  "SPORTS_SCREENING",
  "LIVE_MUSIC",
  "HAPPY_HOUR",
  "OTHER",
];

export type EventFilterValues = {
  category: string;
  date: string;
  barId: string;
};

export const EMPTY_EVENT_FILTERS: EventFilterValues = {
  category: "",
  date: "",
  barId: "",
};

const formatCategory = (category: string) => category.replace(/_/g, " ");

type EventFiltersProps = {
  value: EventFilterValues;
  onChange: (value: EventFilterValues) => void;
  showBarFilter?: boolean;
};

export function EventFilters({ value, onChange, showBarFilter = true }: EventFiltersProps) {
  const [bars, setBars] = useState<Bar[]>([]);

  useEffect(() => {
    if (!showBarFilter) {
      return;
    }
    apiClient
      .get<Bar[]>("/bars")
      .then((response) => setBars(response.data))
      .catch(() => setBars([]));
  }, [showBarFilter]);

  const handleField = <K extends keyof EventFilterValues>(key: K, fieldValue: EventFilterValues[K]) => {
    onChange({ ...value, [key]: fieldValue });
  };

  const hasActiveFilters = Boolean(value.category || value.date || value.barId);

  return (
    <section className="event-filters">
      <div className="filter-fields">
        <label>
          Kategoria
          <select value={value.category} onChange={(event) => handleField("category", event.target.value)}>
            <option value="">Wszystkie</option>
            {EVENT_CATEGORIES.map((category) => (
              <option key={category} value={category}>
                {formatCategory(category)}
              </option>
            ))}
          </select>
        </label>
        <label>
          Data
          <input
            type="date"
            value={value.date}
            onChange={(event) => handleField("date", event.target.value)}
          />
        </label>
        {showBarFilter ? (
          <label>
            Bar
            <select value={value.barId} onChange={(event) => handleField("barId", event.target.value)}>
              <option value="">Wszystkie bary</option>
              {bars.map((bar) => (
                <option key={bar.id} value={String(bar.id)}>
                  {bar.name}
                </option>
              ))}
            </select>
          </label>
        ) : null}
      </div>
      <button
        type="button"
        className="button-secondary"
        onClick={() => onChange(EMPTY_EVENT_FILTERS)}
        disabled={!hasActiveFilters}
      >
        Wyczyść filtry
      </button>
    </section>
  );
}

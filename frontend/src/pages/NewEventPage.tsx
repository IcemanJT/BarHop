import axios from "axios";
import { useEffect, useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import { apiClient } from "../api/apiClient";
import { useAuth } from "../auth/AuthContext";
import { EventForm, type EventFormValues } from "../components/EventForm";
import type { Bar, Event } from "../types/auth";
import {canManageBar} from "../utils/barPermissions";

export function NewEventPage() {
  const { barId } = useParams();
  const navigate = useNavigate();
  const { user, loading } = useAuth();
  const [bar, setBar] = useState<Bar | null>(null);
  const [fetching, setFetching] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!barId) {
      setError("Brak identyfikatora baru.");
      setFetching(false);
      return;
    }
    apiClient
      .get<Bar>(`/bars/${barId}`)
      .then((response) => setBar(response.data))
      .catch(() => setError("Nie udało się pobrać baru."))
      .finally(() => setFetching(false));
  }, [barId]);

    if (loading || fetching) {
    return <main>Ładowanie...</main>;
  }

  if (!user) {
    return (
      <main className="auth-card">
        <h1>Nowy event</h1>
        <p>Musisz się zalogować, żeby dodać event.</p>
        <Link to="/login">Przejdź do logowania</Link>
      </main>
    );
  }

    if (!bar) {
    return (
      <main className="auth-card">
        <h1>Nowy event</h1>
          <p>{error ?? "Nie znaleziono baru."}</p>
        <Link to="/events">Wróć do eventów</Link>
      </main>
    );
  }

    if (!canManageBar(user, bar)) {
        return (
            <main className="auth-card">
                <h1>Nowy event</h1>
                <p>Tylko właściciel tego baru lub administrator może dodawać tu eventy.</p>
                <Link to={`/bars/${bar.id}/events`}>Wróć do eventów baru</Link>
            </main>
        );
    }

  const handleSubmit = (values: EventFormValues) => {
    if (!barId) {
      return;
    }
    setSubmitting(true);
    setError(null);
    apiClient
      .post<Event>(`/bars/${barId}/events`, {
        title: values.title,
        description: values.description ? values.description : null,
        startTime: values.startTime,
        endTime: values.endTime,
        category: values.category ? values.category : null,
        maxParticipants: values.maxParticipants,
      })
      .then((response) => {
        navigate(`/events/${response.data.id}`);
      })
      .catch((err) => {
        const message =
          axios.isAxiosError(err) && typeof err.response?.data === "object" && err.response?.data
            ? (err.response.data as { message?: string }).message ?? "Nie udało się utworzyć eventu."
            : "Nie udało się utworzyć eventu.";
        setError(message);
      })
      .finally(() => setSubmitting(false));
  };

  return (
    <main>
      <section className="page-header">
        <Link to={barId ? `/bars/${barId}/events` : "/events"}>← Wróć do eventów baru</Link>
        <h1>Nowy event</h1>
          <p>Dodajesz event do {bar.name}.</p>
      </section>

      {error ? <p className="form-error page-message">{error}</p> : null}

      <section className="auth-card">
        <EventForm
          submitting={submitting}
          submitLabel="Utwórz event"
          onSubmit={handleSubmit}
          onCancel={() => navigate(barId ? `/bars/${barId}/events` : "/events")}
        />
      </section>
    </main>
  );
}

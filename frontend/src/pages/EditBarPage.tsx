import axios from "axios";
import {useEffect, useState} from "react";
import {Link, useNavigate, useParams} from "react-router-dom";
import {apiClient} from "../api/apiClient";
import {useAuth} from "../auth/AuthContext";
import {BarForm} from "../components/BarForm";
import type {Bar, BarFormValues} from "../types/auth";
import {barFormValuesToRequest} from "../utils/barForm";

export function EditBarPage() {
    const {id} = useParams();
    const navigate = useNavigate();
    const {user, loading} = useAuth();
    const [bar, setBar] = useState<Bar | null>(null);
    const [fetching, setFetching] = useState(true);
    const [submitting, setSubmitting] = useState(false);
    const [deleting, setDeleting] = useState(false);
    const [error, setError] = useState<string | null>(null);

    useEffect(() => {
        if (!id) {
            setError("Brak identyfikatora baru.");
            setFetching(false);
            return;
        }
        apiClient
            .get<Bar>(`/bars/${id}`)
            .then((response) => setBar(response.data))
            .catch(() => setError("Nie udało się pobrać baru."))
            .finally(() => setFetching(false));
    }, [id]);

    if (loading) {
        return <main>Ładowanie...</main>;
    }

    if (!user) {
        return (
            <main className="auth-card">
                <h1>Edycja baru</h1>
                <p>Musisz się zalogować, żeby edytować bar.</p>
                <Link to="/login">Przejdź do logowania</Link>
            </main>
        );
    }

    if (user.role !== "ADMIN" && user.role !== "BAR_OWNER") {
        return (
            <main className="auth-card">
                <h1>Edycja baru</h1>
                <p>Tylko właściciel baru lub administrator może edytować bary.</p>
                <Link to={id ? `/bars/${id}` : "/bars"}>Wróć do baru</Link>
            </main>
        );
    }

    const handleSubmit = (values: BarFormValues) => {
        if (!id) {
            return;
        }
        setSubmitting(true);
        setError(null);
        apiClient
            .put<Bar>(`/bars/${id}`, barFormValuesToRequest(values))
            .then((response) => {
                navigate(`/bars/${response.data.id}`);
            })
            .catch((err) => {
                const message =
                    axios.isAxiosError(err) && typeof err.response?.data === "object" && err.response?.data
                        ? (err.response.data as { message?: string }).message ?? "Nie udało się zaktualizować baru."
                        : "Nie udało się zaktualizować baru.";
                setError(message);
            })
            .finally(() => setSubmitting(false));
    };

    const handleDelete = () => {
        if (!id || !window.confirm("Na pewno usunąć ten bar?")) {
            return;
        }
        setDeleting(true);
        setError(null);
        apiClient
            .delete(`/bars/${id}`)
            .then(() => navigate("/bars"))
            .catch(() => setError("Nie udało się usunąć baru."))
            .finally(() => setDeleting(false));
    };

    return (
        <main>
            <section className="page-header">
                <Link to={id ? `/bars/${id}` : "/bars"}>← Wróć do baru</Link>
                <h1>Edycja baru</h1>
                {bar ? <p>Edytujesz {bar.name}.</p> : null}
            </section>

            {fetching ? <p className="page-message">Ładowanie baru...</p> : null}
            {error ? <p className="form-error page-message">{error}</p> : null}

            {bar ? (
                <section className="auth-card">
                    <BarForm
                        initialBar={bar}
                        submitting={submitting}
                        submitLabel="Zapisz zmiany"
                        onSubmit={handleSubmit}
                        onCancel={() => navigate(`/bars/${bar.id}`)}
                    />
                    <div className="event-actions bar-delete-actions">
                        <button
                            type="button"
                            className="button-secondary"
                            disabled={deleting}
                            onClick={handleDelete}
                        >
                            Usuń bar
                        </button>
                    </div>
                </section>
            ) : null}
        </main>
    );
}

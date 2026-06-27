import axios from "axios";
import {useState} from "react";
import {Link, useNavigate} from "react-router-dom";
import {apiClient} from "../api/apiClient";
import {useAuth} from "../auth/AuthContext";
import {BarForm} from "../components/BarForm";
import type {Bar, BarFormValues} from "../types/auth";
import {barFormValuesToRequest} from "../utils/barForm";

export function NewBarPage() {
    const navigate = useNavigate();
    const {user, loading} = useAuth();
    const [submitting, setSubmitting] = useState(false);
    const [error, setError] = useState<string | null>(null);

    if (loading) {
        return <main>Ładowanie...</main>;
    }

    if (!user) {
        return (
            <main className="auth-card">
                <h1>Nowy bar</h1>
                <p>Musisz się zalogować, żeby dodać bar.</p>
                <Link to="/login">Przejdź do logowania</Link>
            </main>
        );
    }

    if (user.role !== "ADMIN" && user.role !== "BAR_OWNER") {
        return (
            <main className="auth-card">
                <h1>Nowy bar</h1>
                <p>Tylko właściciel baru lub administrator może dodawać bary.</p>
                <Link to="/bars">Wróć do barów</Link>
            </main>
        );
    }

    const handleSubmit = (values: BarFormValues) => {
        setSubmitting(true);
        setError(null);
        apiClient
            .post<Bar>("/bars", barFormValuesToRequest(values))
            .then((response) => {
                navigate(`/bars/${response.data.id}`);
            })
            .catch((err) => {
                const message =
                    axios.isAxiosError(err) && typeof err.response?.data === "object" && err.response?.data
                        ? (err.response.data as { message?: string }).message ?? "Nie udało się utworzyć baru."
                        : "Nie udało się utworzyć baru.";
                setError(message);
            })
            .finally(() => setSubmitting(false));
    };

    return (
        <main>
            <section className="page-header">
                <Link to="/bars">← Wróć do barów</Link>
                <h1>Nowy bar</h1>
                <p>Podaj adres — aplikacja ustawi lokalizację na mapie. Możesz ją potem doprecyzować pinezką.</p>
            </section>

            {error ? <p className="form-error page-message">{error}</p> : null}

            <section className="auth-card">
                <BarForm
                    submitting={submitting}
                    submitLabel="Utwórz bar"
                    onSubmit={handleSubmit}
                    onCancel={() => navigate("/bars")}
                />
            </section>
        </main>
    );
}

import { useState } from "react";
import type { FormEvent } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";

function formatRole(role: string) {
  return role === "USER" ? "Użytkownik" : role;
}

function formatAuthProvider(provider: string) {
  return provider === "GOOGLE" ? "Google" : provider;
}

function getInitials(displayName: string) {
  const initials = displayName
    .trim()
    .split(/\s+/)
    .slice(0, 2)
    .map((part) => part[0])
    .join("");

  return initials || "BH";
}

export function ProfilePage() {
  const { user, loading, updateProfile, logout } = useAuth();
  const navigate = useNavigate();
  const [displayName, setDisplayName] = useState<string | null>(null);
  const [message, setMessage] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setMessage(null);
    setError(null);

    try {
      await updateProfile(currentDisplayName);
      setDisplayName(null);
      setMessage("Profil został zapisany.");
    } catch {
      setError("Nie udało się zapisać profilu.");
    }
  }

  if (loading) {
    return <main>Ładowanie profilu...</main>;
  }

  if (!user) {
    return (
      <main className="auth-card">
        <h1>Profil</h1>
        <p>Musisz się zalogować, żeby zobaczyć profil.</p>
        <Link to="/login">Przejdź do logowania</Link>
      </main>
    );
  }

  const currentDisplayName = displayName ?? user.displayName;

  return (
    <main className="profile-page">
      <section className="profile-hero">
        <h1>Profil</h1>
        <p>Zarządzaj nazwą widoczną w BarHop i sprawdź szczegóły swojego konta.</p>
      </section>

      <section className="profile-layout">
        <article className="profile-card profile-summary-card">
          <div className="profile-avatar-wrap">
            <span className="profile-avatar" aria-hidden="true">
              {getInitials(user.displayName)}
            </span>
          </div>
          <div className="profile-summary-copy">
            <h2>{user.displayName}</h2>
            <p>{user.email}</p>
          </div>
          <div className="profile-badges">
            <span>{formatRole(user.role)}</span>
            <span>{formatAuthProvider(user.authProvider)}</span>
          </div>
        </article>

        <article className="profile-card">
          <div className="profile-section-heading">
            <h2>Ustawienia profilu</h2>
            <p>Nazwa wyświetlana będzie widoczna przy Twoich aktywnościach.</p>
          </div>
          <form onSubmit={handleSubmit} className="form profile-form">
            <label>
              Nazwa wyświetlana
              <input value={currentDisplayName} onChange={(event) => setDisplayName(event.target.value)} required />
              <span>To nazwa, którą widzą inni użytkownicy.</span>
            </label>
            {message ? <p className="form-success">{message}</p> : null}
            {error ? <p className="form-error">{error}</p> : null}
            <button type="submit">Zapisz zmiany</button>
          </form>
        </article>

        <article className="profile-card profile-details-card">
          <div className="profile-section-heading">
            <h2>Dane konta</h2>
            <p>Informacje synchronizowane z kontem logowania.</p>
          </div>
          <dl className="profile-details">
            <div>
              <span className="profile-detail-icon" aria-hidden="true">
                @
              </span>
              <span>
                <dt>E-mail</dt>
                <dd>{user.email}</dd>
              </span>
            </div>
            <div>
              <span className="profile-detail-icon" aria-hidden="true">
                ID
              </span>
              <span>
                <dt>Typ konta</dt>
                <dd>{formatRole(user.role)}</dd>
              </span>
            </div>
            <div>
              <span className="profile-detail-icon" aria-hidden="true">
                G
              </span>
              <span>
                <dt>Logowanie</dt>
                <dd>{formatAuthProvider(user.authProvider)}</dd>
              </span>
            </div>
          </dl>
        </article>

        <article className="profile-card profile-security-card">
          <div className="profile-section-heading">
            <h2>Bezpieczeństwo</h2>
            <p>Zadbaj o bezpieczeństwo swojego konta.</p>
          </div>
          <button
            className="profile-logout-button"
            type="button"
            onClick={() => {
              logout();
              navigate("/");
            }}
          >
            Wyloguj się
          </button>
        </article>
      </section>
    </main>
  );
}

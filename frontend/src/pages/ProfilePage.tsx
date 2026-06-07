import { useEffect, useState } from "react";
import type { FormEvent } from "react";
import { Link } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";

export function ProfilePage() {
  const { user, loading, updateProfile } = useAuth();
  const [displayName, setDisplayName] = useState("");
  const [message, setMessage] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (user) {
      setDisplayName(user.displayName);
    }
  }, [user]);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setMessage(null);
    setError(null);

    try {
      await updateProfile(displayName);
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

  return (
    <main className="auth-card">
      <h1>Profil</h1>
      <form onSubmit={handleSubmit} className="form">
        <label>
          Nazwa wyświetlana
          <input value={displayName} onChange={(event) => setDisplayName(event.target.value)} required />
        </label>
        {message ? <p className="form-success">{message}</p> : null}
        {error ? <p className="form-error">{error}</p> : null}
        <button type="submit">Zapisz profil</button>
      </form>

      <dl className="profile-details">
        <div>
          <dt>E-mail</dt>
          <dd>{user.email}</dd>
        </div>
        <div>
          <dt>Rola</dt>
          <dd>{user.role}</dd>
        </div>
        <div>
          <dt>Provider</dt>
          <dd>{user.authProvider}</dd>
        </div>
      </dl>
    </main>
  );
}

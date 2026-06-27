import { useCallback, useState } from "react";
import axios from "axios";
import { useNavigate } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";
import { GoogleLoginButton } from "./GoogleLoginButton";

export function LoginForm() {
  const { loginWithGoogle } = useAuth();
  const navigate = useNavigate();
  const [error, setError] = useState<string | null>(null);

  const handleGoogleCredential = useCallback(
    async (credential: string) => {
      try {
        setError(null);
        await loginWithGoogle(credential);
        navigate("/profile");
      } catch (error) {
        const message = axios.isAxiosError(error)
          ? error.response?.data?.message
          : null;
        setError(message ?? "Logowanie przez Google nie powiodło się.");
      }
    },
    [loginWithGoogle, navigate],
  );

  return (
    <section className="auth-shell">
      <div className="auth-copy">
        <span className="eyebrow">Google OAuth</span>
        <h1>Wejdź do BarHop jednym kliknięciem.</h1>
        <p>
          Logowanie i rejestracja odbywają się tylko przez konto Google. Jeśli jesteś tu pierwszy raz,
          utworzymy konto automatycznie po potwierdzeniu Google.
        </p>
      </div>
      <div className="auth-card">
        <div className="auth-icon">BH</div>
        <h2>Zaloguj lub zarejestruj się</h2>
        <p>Bez haseł w BarHop, bez osobnego formularza rejestracji.</p>
      <GoogleLoginButton onCredential={handleGoogleCredential} />
        {error ? <p className="form-error">{error}</p> : null}
        <p className="auth-note">
          Po zalogowaniu zobaczysz profil oraz listę swoich eventów.
        </p>
      </div>
    </section>
  );
}

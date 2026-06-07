import { useEffect, useRef, useState } from "react";

declare global {
  interface Window {
    google?: {
      accounts: {
        id: {
          initialize: (config: {
            client_id: string;
            callback: (response: { credential?: string }) => void;
          }) => void;
          renderButton: (
            element: HTMLElement,
            options: { theme: "outline" | "filled_blue"; size: "large"; width?: number },
          ) => void;
        };
      };
    };
  }
}

type GoogleLoginButtonProps = {
  onCredential: (credential: string) => Promise<void>;
};

export function GoogleLoginButton({ onCredential }: GoogleLoginButtonProps) {
  const containerRef = useRef<HTMLDivElement | null>(null);
  const [error, setError] = useState<string | null>(null);
  const clientId = import.meta.env.VITE_GOOGLE_CLIENT_ID;

  useEffect(() => {
    if (!clientId) {
      setError("Google auth wymaga VITE_GOOGLE_CLIENT_ID.");
      return;
    }

    const script = document.createElement("script");
    script.src = "https://accounts.google.com/gsi/client";
    script.async = true;
    script.defer = true;
    script.onload = () => {
      if (!window.google || !containerRef.current) {
        setError("Nie udało się załadować Google Sign-In.");
        return;
      }

      window.google.accounts.id.initialize({
        client_id: clientId,
        callback: async (response) => {
          if (!response.credential) {
            setError("Google nie zwrócił tokena logowania.");
            return;
          }
          setError(null);
          await onCredential(response.credential);
        },
      });
      window.google.accounts.id.renderButton(containerRef.current, {
        theme: "outline",
        size: "large",
        width: 280,
      });
    };
    script.onerror = () => setError("Nie udało się załadować skryptu Google.");
    document.body.appendChild(script);

    return () => {
      document.body.removeChild(script);
    };
  }, [clientId, onCredential]);

  return (
    <div className="google-login">
      <div ref={containerRef} />
      {error ? <p className="form-error">{error}</p> : null}
    </div>
  );
}

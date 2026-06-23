import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { apiClient } from "../api/apiClient";
import {useAuth} from "../auth/AuthContext";
import type { Bar } from "../types/auth";
import {formatOpeningHours, hasOpeningHours} from "../utils/barOpeningHours";

export function BarsPage() {
  const {user} = useAuth();
  const [bars, setBars] = useState<Bar[]>([]);
  const [fetching, setFetching] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const canManage = !!user && (user.role === "ADMIN" || user.role === "BAR_OWNER");

  useEffect(() => {
    apiClient
      .get<Bar[]>("/bars")
      .then((response) => setBars(response.data))
      .catch(() => setError("Nie udało się pobrać barów."))
      .finally(() => setFetching(false));
  }, []);

  return (
    <main>
      <section className="page-header bar-events-header">
        <div>
          <h1>Bary</h1>
          <p>Wybierz lokal, żeby zobaczyć jego wydarzenia.</p>
        </div>
        <div className="bar-card-actions">
          <Link className="button-link secondary" to="/map">
            Pokaż na mapie
          </Link>
          {canManage ? (
              <Link className="button-link" to="/admin/bars/new">
                + Dodaj bar
              </Link>
          ) : null}
        </div>
      </section>

      {fetching ? <p className="page-message">Ładowanie barów...</p> : null}
      {error ? <p className="form-error page-message">{error}</p> : null}

      {!fetching && bars.length === 0 && !error ? (
        <p className="page-message">Brak barów do wyświetlenia.</p>
      ) : null}

      <ul className="bar-list">
        {bars.map((bar) => (
          <li key={bar.id} className="bar-card">
            <div className="bar-card-head">
              <h2>
                <Link to={`/bars/${bar.id}/events`}>{bar.name}</Link>
              </h2>
              {hasOpeningHours(bar.opensAt, bar.closesAt) ? (
                  <span className="badge">{formatOpeningHours(bar.opensAt, bar.closesAt)}</span>
              ) : null}
            </div>
            <p className="bar-address">{bar.address}</p>
            {bar.description ? <p>{bar.description}</p> : null}
            <div className="bar-card-actions">
              <Link className="button-link secondary" to={`/bars/${bar.id}`}>
                Szczegóły
              </Link>
              <Link className="button-link" to={`/bars/${bar.id}/events`}>
                Zobacz eventy
              </Link>
            </div>
          </li>
        ))}
      </ul>
    </main>
  );
}

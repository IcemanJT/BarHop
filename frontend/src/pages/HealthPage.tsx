import { useEffect, useState } from "react";
import { apiClient } from "../api/apiClient";

export function HealthPage() {
  const [status, setStatus] = useState<string>("loading");

  useEffect(() => {
    apiClient
      .get("/health")
      .then((response) => setStatus(response.data.status))
      .catch(() => setStatus("backend unavailable"));
  }, []);

  return (
    <main>
      <h1>Backend health</h1>
      <p>Status: {status}</p>
    </main>
  );
}
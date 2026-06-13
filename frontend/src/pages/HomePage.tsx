import { Link } from "react-router-dom";

export function HomePage() {
  return (
    <main className="home-page">
      <section className="hero-section">
        <div className="hero-copy">
          <span className="eyebrow">BarHop Kraków</span>
          <h1>Znajdź bar, wybierz event i wskocz na listę.</h1>
          <p>
            BarHop pomaga odkrywać quiz nighty, karaoke, planszówki, transmisje meczów i happy hours
            w lokalach blisko Ciebie.
          </p>
          <div className="home-actions">
            <Link className="button-link" to="/login">
              Kontynuuj z Google
            </Link>
            <Link className="button-link secondary" to="/events">
              Zobacz eventy
            </Link>
            <a className="button-link secondary" href="#how-it-works">
              Jak to działa
            </a>
          </div>
        </div>

        <div className="hero-preview" aria-label="Podgląd eventu BarHop">
          <div className="preview-map">
            <span className="map-pin one" />
            <span className="map-pin two" />
            <span className="map-pin three" />
          </div>
          <div className="preview-card">
            <span className="badge">QUIZ NIGHT</span>
            <h2>Trivia & Craft Beer</h2>
            <p>Demo Bar, Rynek Główny</p>
            <div className="capacity-row">
              <span>12/20 miejsc</span>
              <span>Dzisiaj 20:00</span>
            </div>
          </div>
        </div>
      </section>

      <section id="how-it-works" className="feature-grid">
        <article>
          <span>1</span>
          <h2>Zaloguj się Google</h2>
          <p>Konto tworzy się automatycznie po pierwszym poprawnym logowaniu OAuth.</p>
        </article>
        <article>
          <span>2</span>
          <h2>Przeglądaj eventy</h2>
          <p>Wybierz lokal i zobacz wydarzenia, kategorie oraz limity miejsc.</p>
        </article>
        <article>
          <span>3</span>
          <h2>Dołącz do wydarzenia</h2>
          <p>Po dołączeniu event pojawi się na Twojej liście w widoku “Moje eventy”.</p>
        </article>
      </section>
    </main>
  );
}

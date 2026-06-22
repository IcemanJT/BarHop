import { BrowserRouter, Link, Route, Routes } from "react-router-dom";
import { AuthProvider } from "./auth/AuthContext";
import { UserMenu } from "./components/UserMenu";
import {BarDetailsPage} from "./pages/BarDetailsPage";
import { BarEventsPage } from "./pages/BarEventsPage";
import { BarsPage } from "./pages/BarsPage";
import {EditBarPage} from "./pages/EditBarPage";
import { EventDetailsPage } from "./pages/EventDetailsPage";
import { EventParticipantsPage } from "./pages/EventParticipantsPage";
import { HomePage } from "./pages/HomePage";
import { EventsPage } from "./pages/EventsPage";
import { HealthPage } from "./pages/HealthPage";
import { LoginPage } from "./pages/LoginPage";
import {MapPage} from "./pages/MapPage";
import { MyEventsPage } from "./pages/MyEventsPage";
import {NewBarPage} from "./pages/NewBarPage";
import { NewEventPage } from "./pages/NewEventPage";
import { ProfilePage } from "./pages/ProfilePage";
import { RegisterPage } from "./pages/RegisterPage";
import "./App.css";

function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <nav className="top-nav">
          <div className="nav-links">
            <Link className="brand-link" to="/">
              BarHop
            </Link>
            <Link to="/map">Mapa</Link>
            <Link to="/bars">Bary</Link>
            <Link to="/events">Eventy</Link>
            <Link to="/my-events">Moje eventy</Link>
            <Link to="/health">Health</Link>
          </div>
          <UserMenu />
        </nav>

        <Routes>
          <Route path="/" element={<HomePage />} />
          <Route path="/map" element={<MapPage/>}/>
          <Route path="/bars" element={<BarsPage />} />
          <Route path="/bars/:id" element={<BarDetailsPage/>}/>
          <Route path="/admin/bars/new" element={<NewBarPage/>}/>
          <Route path="/admin/bars/:id/edit" element={<EditBarPage/>}/>
          <Route path="/events" element={<EventsPage />} />
          <Route path="/events/:id" element={<EventDetailsPage />} />
          <Route path="/events/:eventId/participants" element={<EventParticipantsPage />} />
          <Route path="/bars/:barId/events" element={<BarEventsPage />} />
          <Route path="/bars/:barId/events/new" element={<NewEventPage />} />
          <Route path="/health" element={<HealthPage />} />
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />
          <Route path="/profile" element={<ProfilePage />} />
          <Route path="/my-events" element={<MyEventsPage />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}

export default App;

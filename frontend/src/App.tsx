import { BrowserRouter, Link, Route, Routes } from "react-router-dom";
import { AuthProvider } from "./auth/AuthContext";
import { UserMenu } from "./components/UserMenu";
import { HomePage } from "./pages/HomePage";
import { HealthPage } from "./pages/HealthPage";
import { LoginPage } from "./pages/LoginPage";
import { MyEventsPage } from "./pages/MyEventsPage";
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
            <Link to="/health">Health</Link>
            <Link to="/my-events">Moje eventy</Link>
          </div>
          <UserMenu />
        </nav>

        <Routes>
          <Route path="/" element={<HomePage />} />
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
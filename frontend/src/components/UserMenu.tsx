import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";

export function UserMenu() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  if (!user) {
    return (
      <div className="user-menu">
        <Link className="nav-cta" to="/login">
          Kontynuuj z Google
        </Link>
      </div>
    );
  }

  return (
    <div className="user-menu">
      <span>{user.displayName}</span>
      <Link to="/profile">Profil</Link>
      <Link to="/my-events">Moje eventy</Link>
      <button
        type="button"
        onClick={() => {
          logout();
          navigate("/");
        }}
      >
        Wyloguj
      </button>
    </div>
  );
}

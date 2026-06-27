import { Link, NavLink } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";

function getInitials(displayName: string) {
  const initials = displayName
    .trim()
    .split(/\s+/)
    .slice(0, 2)
    .map((part) => part[0])
    .join("");

  return initials || "BH";
}

export function UserMenu() {
  const { user } = useAuth();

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
      <NavLink className="user-avatar-link" to="/profile" aria-label="Profil użytkownika">
        {getInitials(user.displayName)}
      </NavLink>
    </div>
  );
}

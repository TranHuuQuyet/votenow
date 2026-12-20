import { Link, NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { StatusBadge } from './StatusBadge';

export function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = async () => {
    await logout();
    navigate('/login');
  };

  return (
    <header className="navbar">
      <a href="#main-content" className="skip-link">
        Skip to main content
      </a>
      <div className="navbar-inner">
        <Link to="/" className="brand-link" data-testid="nav-brand">
          VoteNow
        </Link>

        <nav className="nav-links" aria-label="Main navigation">
          <NavLink to="/" end className={({ isActive }) => `nav-link${isActive ? ' active' : ''}`}>
            Explore
          </NavLink>
          {user && (
            <NavLink to="/organizations" className={({ isActive }) => `nav-link${isActive ? ' active' : ''}`}>
              Organizations
            </NavLink>
          )}
          {user?.platformRole === 'ADMIN' && (
            <NavLink to="/admin" className={({ isActive }) => `nav-link${isActive ? ' active' : ''}`}>
              Admin
            </NavLink>
          )}
          {user ? (
            <>
              <NavLink to="/profile" className={({ isActive }) => `nav-link${isActive ? ' active' : ''}`} data-testid="nav-profile">
                {user.displayName}
              </NavLink>
              <StatusBadge value={user.platformRole} />
              <button type="button" className="btn btn-sm" onClick={() => void handleLogout()} data-testid="nav-logout-btn">
                Sign Out
              </button>
            </>
          ) : (
            <>
              <NavLink to="/login" className={({ isActive }) => `nav-link${isActive ? ' active' : ''}`} data-testid="nav-login">
                Sign In
              </NavLink>
              <NavLink to="/register" className="btn btn-primary btn-sm" data-testid="nav-register">
                Register
              </NavLink>
            </>
          )}
        </nav>
      </div>
    </header>
  );
}

import type { ReactNode } from "react";
import Notice from "./Notice";
import { Link, NavLink, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

export default function Layout({ children }: { children: ReactNode }) {
  const { isAuthenticated, user, logout } = useAuth();
  const navigate = useNavigate();

  const onLogout = () => {
    logout();
    navigate("/login");
  };

  return (
    <div className="app-shell">
      <header className="navbar navbar-expand-lg navbar-dark marketplace-nav sticky-top">
        <div className="container-fluid px-4">
          <Link className="navbar-brand fw-bold text-uppercase" to="/">
            Campus Marketplace
          </Link>
          <button
            className="navbar-toggler"
            aria-label="Toggle navigation"
            type="button"
            data-bs-toggle="collapse"
            data-bs-target="#navMenu"
          >
            <span className="navbar-toggler-icon" />
          </button>
          <div className="collapse navbar-collapse" id="navMenu">
            <div className="navbar-nav ms-auto gap-2 align-items-lg-center">
              <NavLink className="nav-link" to="/browse">
                Browse
              </NavLink>
              {isAuthenticated && (
                <NavLink className="nav-link" to="/listings/new">
                  Create Listing
                </NavLink>
              )}
              {isAuthenticated && (
                <NavLink className="nav-link" to="/listings/mine">
                  My Listings
                </NavLink>
              )}
              {isAuthenticated && (
                <NavLink className="nav-link" to="/wishlist">
                  Wishlist
                </NavLink>
              )}
              {isAuthenticated && (
                <NavLink className="nav-link" to="/profile">
                  Profile
                </NavLink>
              )}
              {user?.admin && (
                <NavLink className="nav-link" to="/admin">
                  Moderation
                </NavLink>
              )}
              {!isAuthenticated ? (
                <>
                  <NavLink className="nav-link" to="/register">
                    Register
                  </NavLink>
                  <NavLink
                    className="btn btn-warning btn-sm rounded-pill px-3"
                    to="/login"
                  >
                    Login
                  </NavLink>
                </>
              ) : (
                <>
                  <span className="navbar-text text-light small">
                    {user?.name}
                  </span>
                  <button
                    className="btn btn-outline-light btn-sm rounded-pill"
                    onClick={onLogout}
                  >
                    Logout
                  </button>
                </>
              )}
            </div>
          </div>
        </div>
      </header>
      <a className="visually-hidden-focusable" href="#main">
        Skip to content
      </a>
      <main id="main">{children}</main>
      <Notice />
      <footer className="container py-4 border-top d-flex justify-content-between flex-wrap gap-2">
        <span>Campus Marketplace</span>
        <span className="text-muted small">Less waste. More campus life.</span>
      </footer>
    </div>
  );
}

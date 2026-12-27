import { isAxiosError } from "axios";
import { useState, type FormEvent } from "react";
import { useNavigate, Link } from "react-router-dom";
import { loginUser } from "../api/auth";
import { useAuth } from "../context/AuthContext";

export default function LoginPage() {
  const navigate = useNavigate();
  const { login } = useAuth();
  const [form, setForm] = useState({ email: "", password: "" });
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  const submit = async (event: FormEvent) => {
    event.preventDefault();
    setError("");
    setBusy(true);
    try {
      const data = await loginUser(form);
      if (!data.token || !data.user) throw new Error("No session returned");
      login(data.token, data.user);
      navigate("/browse");
    } catch (error) {
      setError(
        isAxiosError(error)
          ? error.response?.data?.message || "Unable to sign in"
          : "Unable to sign in",
      );
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="auth-page container py-5">
      <div className="row justify-content-center">
        <div className="col-md-6 col-lg-5">
          <div className="card border-0 shadow-lg auth-card">
            <div className="card-body p-4 p-md-5">
              <h2 className="fw-bold mb-2">Login</h2>
              <p className="text-muted mb-4">
                Access your listings, wishlist, and profile.
              </p>
              {error && <div className="alert alert-danger">{error}</div>}
              <form onSubmit={submit} className="d-grid gap-3">
                <input
                  required
                  className="form-control form-control-lg"
                  aria-label="Email"
                  placeholder="Email"
                  type="email"
                  value={form.email}
                  onChange={(e) => setForm({ ...form, email: e.target.value })}
                />
                <input
                  required
                  className="form-control form-control-lg"
                  aria-label="Password"
                  placeholder="Password"
                  type="password"
                  value={form.password}
                  onChange={(e) =>
                    setForm({ ...form, password: e.target.value })
                  }
                />
                <button
                  disabled={busy}
                  className="btn btn-dark btn-lg rounded-pill"
                >
                  Login
                </button>
              </form>
              <div className="text-center mt-3">
                <Link to="/register">Need an account? Register</Link>
                <div className="mt-2">
                  <Link to="/verify-email">
                    Verify email or request a new link
                  </Link>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}

import { useState, type FormEvent } from "react";
import { Link, useNavigate } from "react-router-dom";
import { registerUser } from "../api/auth";
import { useAuth } from "../context/AuthContext";

export default function RegisterPage() {
  const navigate = useNavigate();
  const { login } = useAuth();
  const [form, setForm] = useState({
    name: "",
    email: "",
    password: "",
    phone: "",
    college: "",
  });
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  const submit = async (event: FormEvent) => {
    event.preventDefault();
    setError("");
    setBusy(true);
    try {
      const data = await registerUser(form);
      if (data.verificationRequired) {
        navigate("/verify-email", { state: { email: form.email } });
        return;
      }
      if (!data.token || !data.user) throw new Error("No session returned");
      login(data.token, data.user);
      navigate("/browse");
    } catch {
      setError("Registration failed. Check your inputs.");
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="auth-page container py-5">
      <div className="row justify-content-center">
        <div className="col-md-8 col-lg-6">
          <div className="card border-0 shadow-lg auth-card">
            <div className="card-body p-4 p-md-5">
              <h2 className="fw-bold mb-2">Register</h2>
              <p className="text-muted mb-4">
                Create your campus seller account.
              </p>
              {error && <div className="alert alert-danger">{error}</div>}
              <form onSubmit={submit} className="row g-3">
                <div className="col-12">
                  <input
                    required
                    className="form-control form-control-lg"
                    aria-label="Full name"
                    placeholder="Full name"
                    value={form.name}
                    onChange={(e) => setForm({ ...form, name: e.target.value })}
                  />
                </div>
                <div className="col-md-6">
                  <input
                    required
                    className="form-control form-control-lg"
                    aria-label="Email"
                    placeholder="Email"
                    type="email"
                    value={form.email}
                    onChange={(e) =>
                      setForm({ ...form, email: e.target.value })
                    }
                  />
                </div>
                <div className="col-md-6">
                  <input
                    required
                    className="form-control form-control-lg"
                    aria-label="Phone"
                    placeholder="Phone"
                    value={form.phone}
                    onChange={(e) =>
                      setForm({ ...form, phone: e.target.value })
                    }
                  />
                </div>
                <div className="col-md-6">
                  <input
                    required
                    className="form-control form-control-lg"
                    aria-label="College"
                    placeholder="College"
                    value={form.college}
                    onChange={(e) =>
                      setForm({ ...form, college: e.target.value })
                    }
                  />
                </div>
                <div className="col-md-6">
                  <input
                    required
                    className="form-control form-control-lg"
                    aria-label="Password"
                    placeholder="Password"
                    type="password"
                    minLength={8}
                    maxLength={72}
                    autoComplete="new-password"
                    value={form.password}
                    onChange={(e) =>
                      setForm({ ...form, password: e.target.value })
                    }
                  />
                </div>
                <div className="col-12">
                  <button
                    disabled={busy}
                    className="btn btn-dark btn-lg rounded-pill w-100"
                  >
                    Create account
                  </button>
                </div>
              </form>
              <div className="text-center mt-3">
                <Link to="/login">Already registered? Login</Link>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}

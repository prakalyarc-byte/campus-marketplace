import { useEffect, useState, type FormEvent } from "react";
import { Link, useLocation } from "react-router-dom";
import { isAxiosError } from "axios";
import api from "../api/client";
export default function VerifyEmailPage() {
  const location = useLocation();
  const [token, setToken] = useState(
    () => new URLSearchParams(window.location.hash.slice(1)).get("token") || "",
  );
  const [email, setEmail] = useState<string>(location.state?.email || "");
  const [busy, setBusy] = useState(false);
  const [verified, setVerified] = useState(false);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  useEffect(() => {
    const incoming = new URLSearchParams(location.hash.slice(1)).get("token");
    if (incoming) {
      setToken(incoming);
      setVerified(false);
      setError("");
      setMessage("");
      window.history.replaceState(
        window.history.state,
        "",
        window.location.pathname + window.location.search,
      );
    }
  }, [location.hash]);
  async function submit(event: FormEvent) {
    event.preventDefault();
    setBusy(true);
    setError("");
    try {
      if (token && !verified) {
        await api.post("/auth/verify-email", { token });
        setVerified(true);
        setMessage("Email verified. You can now sign in.");
      } else {
        const response = await api.post("/auth/resend-verification", { email });
        setMessage(response.data.message);
      }
    } catch (error) {
      setError(
        isAxiosError(error)
          ? error.response?.data?.message || "Please try again."
          : "Please try again.",
      );
    } finally {
      setBusy(false);
    }
  }
  return (
    <section className="container py-5">
      <div
        className="card border-0 shadow-sm mx-auto"
        style={{ maxWidth: 540 }}
      >
        <div className="card-body p-4 p-md-5">
          <h1 className="h2">Verify your email</h1>
          <p className="text-muted">
            Open the link in your email to confirm ownership of your address.
            Links expire after 30 minutes.
          </p>
          {message && (
            <p className="alert alert-success" role="status">
              {message}
            </p>
          )}
          {error && (
            <p className="alert alert-danger" role="alert">
              {error}
            </p>
          )}
          {!verified && (
            <form onSubmit={submit} className="d-grid gap-3">
              {!token && (
                <label>
                  Email address
                  <input
                    required
                    type="email"
                    maxLength={180}
                    className="form-control"
                    autoComplete="email"
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                  />
                </label>
              )}
              <button className="btn btn-dark" disabled={busy}>
                {busy
                  ? "Please wait..."
                  : token
                    ? "Confirm email address"
                    : "Send verification email"}
              </button>
            </form>
          )}
          <div className="mt-3">
            <Link to="/login">Return to sign in</Link>
          </div>
          {token && !verified && (
            <div className="mt-2">
              <a href="/verify-email">Request a new link</a>
            </div>
          )}
        </div>
      </div>
    </section>
  );
}

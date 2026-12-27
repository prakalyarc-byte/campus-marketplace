import { useEffect, useState, type FormEvent } from "react";
import { useAuth } from "../context/AuthContext";
import { updateProfile } from "../api/auth";

export default function ProfilePage() {
  const { user, refreshUser } = useAuth();
  const [form, setForm] = useState({ name: "", phone: "", college: "" });

  useEffect(() => {
    if (user) {
      setForm({ name: user.name, phone: user.phone, college: user.college });
    }
  }, [user]);

  const submit = async (event: FormEvent) => {
    event.preventDefault();
    try {
      await updateProfile(form);
      await refreshUser();
      window.dispatchEvent(
        new CustomEvent("notice", { detail: "Profile saved." }),
      );
    } catch {}
  };

  return (
    <div className="container py-5">
      <div className="row justify-content-center">
        <div className="col-lg-6">
          <div className="card border-0 shadow-sm">
            <div className="card-body p-4 p-md-5">
              <h2 className="fw-bold mb-4">Profile</h2>
              <form className="d-grid gap-3" onSubmit={submit}>
                <input
                  required
                  className="form-control form-control-lg"
                  aria-label="Name"
                  value={form.name}
                  onChange={(e) => setForm({ ...form, name: e.target.value })}
                />
                <input
                  required
                  className="form-control form-control-lg"
                  aria-label="Phone"
                  value={form.phone}
                  onChange={(e) => setForm({ ...form, phone: e.target.value })}
                />
                <input
                  required
                  className="form-control form-control-lg"
                  aria-label="College"
                  value={form.college}
                  onChange={(e) =>
                    setForm({ ...form, college: e.target.value })
                  }
                />
                <button className="btn btn-dark btn-lg rounded-pill">
                  Save Changes
                </button>
              </form>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}

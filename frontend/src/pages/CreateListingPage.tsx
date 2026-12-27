import { useEffect, useState, type FormEvent } from "react";
import { useNavigate, useParams } from "react-router-dom";
import {
  createItem,
  updateItem,
  fetchCategories,
  fetchItem,
} from "../api/catalog";
import api from "../api/client";
import { notify } from "../components/Notice";
import type { Category } from "../types";
export default function ListingForm() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [categories, setCategories] = useState<Category[]>([]);
  const [busy, setBusy] = useState(false);
  const [loading, setLoading] = useState(Boolean(id));
  const [images, setImages] = useState<string[]>([]);
  const [form, setForm] = useState({
    title: "",
    description: "",
    price: "",
    condition: "GOOD",
    categoryId: "",
  });
  useEffect(() => {
    void fetchCategories()
      .then(setCategories)
      .catch(() => {});
    if (id)
      void fetchItem(id)
        .then((item) => {
          setForm({
            title: item.title,
            description: item.description,
            price: String(item.price),
            condition: item.condition,
            categoryId: String(item.categoryId),
          });
          setImages(item.imageUrls);
          setLoading(false);
        })
        .catch(() => navigate("/listings/mine"));
  }, [id]);
  async function upload(files: FileList | null) {
    if (!files) return;
    setBusy(true);
    try {
      for (const file of Array.from(files).slice(0, 8 - images.length)) {
        const data = new FormData();
        data.append("file", file);
        const response = await api.post<{ url: string }>("/images", data);
        setImages((current) => [...current, response.data.url]);
      }
    } catch {
    } finally {
      setBusy(false);
    }
  }
  async function submit(event: FormEvent) {
    event.preventDefault();
    setBusy(true);
    try {
      const payload = { ...form, imageUrls: images };
      const item = id
        ? await updateItem(id, payload)
        : await createItem(payload);
      notify(id ? "Listing updated." : "Your listing is live.");
      navigate(`/items/${item.id}`);
    } catch {
    } finally {
      setBusy(false);
    }
  }
  if (loading)
    return (
      <div className="container py-5" role="status">
        Loading listing…
      </div>
    );
  return (
    <section className="container py-5">
      <div className="listing-form card border-0 shadow-sm mx-auto">
        <form className="card-body p-4 p-md-5 d-grid gap-3" onSubmit={submit}>
          <span className="eyebrow">Give it a second life</span>
          <h1>{id ? "Edit your listing" : "Sell something useful"}</h1>
          <p className="text-muted">
            A few details help your next buyer find it.
          </p>
          <label>
            Title
            <input
              required
              maxLength={180}
              className="form-control"
              value={form.title}
              onChange={(e) => setForm({ ...form, title: e.target.value })}
            />
          </label>
          <label>
            Description
            <textarea
              required
              maxLength={10000}
              rows={5}
              className="form-control"
              value={form.description}
              onChange={(e) =>
                setForm({ ...form, description: e.target.value })
              }
            />
          </label>
          <div className="row g-3">
            <label className="col-md-4">
              Price (INR)
              <input
                required
                type="number"
                min="0.01"
                max="9999999999.99"
                step="0.01"
                className="form-control"
                value={form.price}
                onChange={(e) => setForm({ ...form, price: e.target.value })}
              />
            </label>
            <label className="col-md-4">
              Condition
              <select
                className="form-select"
                value={form.condition}
                onChange={(e) =>
                  setForm({ ...form, condition: e.target.value })
                }
              >
                {["NEW", "LIKE_NEW", "GOOD", "FAIR", "POOR"].map((c) => (
                  <option key={c} value={c}>
                    {c.replace("_", " ")}
                  </option>
                ))}
              </select>
            </label>
            <label className="col-md-4">
              Category
              <select
                required
                className="form-select"
                value={form.categoryId}
                onChange={(e) =>
                  setForm({ ...form, categoryId: e.target.value })
                }
              >
                <option value="">Select category</option>
                {categories.map((c) => (
                  <option key={c.id} value={c.id}>
                    {c.name}
                  </option>
                ))}
              </select>
            </label>
          </div>
          <label>
            Photos
            <input
              disabled={busy || images.length >= 8}
              type="file"
              accept="image/jpeg,image/png"
              multiple
              className="form-control"
              onChange={(e) => void upload(e.target.files)}
            />
            <span className="small text-muted">
              Up to 8 JPEG or PNG images, 5 MB each.
            </span>
          </label>
          <div className="d-flex gap-3 flex-wrap">
            {images.map((url, i) => (
              <div key={url}>
                <img
                  className="upload-preview"
                  src={url}
                  alt={`Product photo ${i + 1}`}
                />
                <button
                  type="button"
                  className="btn btn-sm btn-outline-danger d-block mt-2"
                  onClick={() =>
                    setImages(images.filter((_, index) => index !== i))
                  }
                >
                  Remove photo {i + 1}
                </button>
              </div>
            ))}
          </div>
          <button disabled={busy} className="btn btn-dark btn-lg">
            {busy ? "Saving…" : id ? "Save changes" : "Publish listing"}
          </button>
        </form>
      </div>
    </section>
  );
}

import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { addToWishlist, fetchItem } from "../api/catalog";
import api from "../api/client";
import { useAuth } from "../context/AuthContext";
import { notify } from "../components/Notice";
import type { Item } from "../types";
export default function ItemDetailsPage() {
  const { id } = useParams();
  const { user, isAuthenticated } = useAuth();
  const [item, setItem] = useState<Item | null>(null);
  const [failed, setFailed] = useState(false);
  const [photo, setPhoto] = useState(0);
  const [contact, setContact] = useState<{
    email: string;
    phone: string;
  } | null>(null);
  useEffect(() => {
    if (id)
      void fetchItem(id)
        .then(setItem)
        .catch(() => setFailed(true));
  }, [id]);
  if (failed)
    return (
      <div className="container py-5">
        <h1>Listing unavailable</h1>
        <Link to="/browse">Back to marketplace</Link>
      </div>
    );
  if (!item)
    return (
      <div className="container py-5" role="status">
        Loading listing…
      </div>
    );
  return (
    <section className="container py-5">
      <Link to="/browse" className="text-muted">
        ← Back to marketplace
      </Link>
      <div className="row g-5 mt-2">
        <div className="col-lg-6">
          <img
            className="detail-photo"
            src={item.imageUrls[photo] || "/placeholder.svg"}
            alt={item.title}
          />
          <div className="d-flex gap-2 mt-3 flex-wrap">
            {item.imageUrls.map((url, i) => (
              <button
                className="btn p-0"
                key={url}
                onClick={() => setPhoto(i)}
                aria-label={`View photo ${i + 1}`}
              >
                <img className="upload-preview" src={url} alt="" />
              </button>
            ))}
          </div>
        </div>
        <div className="col-lg-6">
          <span className="badge text-bg-light">
            {item.categoryName} · {item.status}
          </span>
          <h1 className="mt-3">{item.title}</h1>
          <p className="display-6 fw-bold my-4">
            {new Intl.NumberFormat("en-IN", {
              style: "currency",
              currency: "INR",
            }).format(item.price)}
          </p>
          <p className="item-description">{item.description}</p>
          <p className="text-muted">
            {item.condition.replace("_", " ")} · {item.sellerCollege}
          </p>
          <div className="seller-panel p-4 my-4">
            <strong>{item.sellerName}</strong>
            <p className="small text-muted mb-0">
              Arrange collection in a public place on campus. Check the item
              before paying.
            </p>
          </div>
          {!isAuthenticated ? (
            <Link className="btn btn-dark" to="/login">
              Sign in to save or contact seller
            </Link>
          ) : item.sellerId === user?.id ? (
            <Link className="btn btn-dark" to={`/listings/edit/${item.id}`}>
              Edit listing
            </Link>
          ) : (
            <div className="d-flex gap-2 flex-wrap">
              <button
                className="btn btn-outline-dark"
                onClick={() =>
                  void addToWishlist(String(item.id))
                    .then(() => notify("Saved to your wishlist."))
                    .catch(() => {})
                }
              >
                Save item
              </button>
              <button
                disabled={item.status === "SOLD"}
                className="btn btn-dark"
                onClick={() =>
                  void api
                    .get(`/contact/${item.id}`)
                    .then((r) => setContact(r.data))
                    .catch(() => {})
                }
              >
                Contact seller
              </button>
            </div>
          )}
          {contact && (
            <div className="alert alert-success mt-3">
              <a href={`mailto:${contact.email}`}>Email {contact.email}</a>
              <p className="mb-0">Phone: {contact.phone}</p>
            </div>
          )}
        </div>
      </div>
    </section>
  );
}

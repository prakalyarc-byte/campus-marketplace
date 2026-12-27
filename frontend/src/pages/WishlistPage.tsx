import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { fetchWishlist, removeFromWishlist } from "../api/catalog";
import type { WishlistEntry } from "../types";

export default function WishlistPage() {
  const [items, setItems] = useState<WishlistEntry[]>([]);

  const load = async () => {
    setItems(await fetchWishlist());
  };

  useEffect(() => {
    void load().catch(() => {});
  }, []);

  return (
    <div className="container py-5">
      <h2 className="fw-bold mb-4">Wishlist</h2>
      {!items.length && (
        <p className="text-muted">
          Your saved items will appear here.{" "}
          <Link to="/browse">Explore the marketplace</Link>
        </p>
      )}
      <div className="row g-4">
        {items.map((entry) => (
          <div key={entry.id} className="col-md-6 col-lg-4">
            <div className="card border-0 shadow-sm h-100">
              <img
                src={entry.item.imageUrls[0] || "/placeholder.svg"}
                className="card-img-top marketplace-card-image"
                alt={entry.item.title}
              />
              <div className="card-body d-flex flex-column">
                <h5>{entry.item.title}</h5>
                <div className="text-muted small mb-3">
                  ₹{entry.item.price.toFixed(0)} | {entry.item.categoryName}
                </div>
                <div className="d-flex gap-2 mt-auto">
                  <Link
                    to={`/items/${entry.item.id}`}
                    className="btn btn-outline-dark btn-sm rounded-pill"
                  >
                    View
                  </Link>
                  <button
                    className="btn btn-outline-danger btn-sm rounded-pill"
                    onClick={() =>
                      void removeFromWishlist(String(entry.item.id))
                        .then(load)
                        .catch(() => {})
                    }
                  >
                    Remove
                  </button>
                </div>
              </div>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}

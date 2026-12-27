import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { deleteItem, fetchMyListings, markItemSold } from "../api/catalog";
import type { Item, PageResponse } from "../types";

export default function MyListingsPage() {
  const [items, setItems] = useState<PageResponse<Item> | null>(null);

  const [page, setPage] = useState(0);
  const load = async () => {
    setItems(await fetchMyListings({ page, size: 20 }));
  };

  useEffect(() => {
    void load().catch(() => {});
  }, [page]);

  return (
    <div className="container py-5">
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h2 className="fw-bold mb-0">My Listings</h2>
        <Link to="/listings/new" className="btn btn-dark rounded-pill">
          New Listing
        </Link>
      </div>
      {items && !items.content.length && (
        <p>
          You have no listings yet. Create your first listing to get started.
        </p>
      )}
      <div className="row g-3">
        {items?.content.map((item) => (
          <div key={item.id} className="col-12">
            <div className="card border-0 shadow-sm">
              <div className="card-body d-flex flex-column flex-md-row justify-content-between gap-3">
                <div>
                  <h5 className="mb-1">{item.title}</h5>
                  <div className="text-muted small">
                    ₹{item.price.toFixed(0)} | {item.categoryName} |{" "}
                    {item.status}
                  </div>
                </div>
                <div className="d-flex gap-2 flex-wrap">
                  <Link
                    className="btn btn-outline-dark btn-sm rounded-pill"
                    to={`/listings/edit/${item.id}`}
                  >
                    Edit
                  </Link>
                  <button
                    disabled={item.status === "SOLD"}
                    className="btn btn-outline-success btn-sm rounded-pill"
                    onClick={() =>
                      void markItemSold(String(item.id))
                        .then(load)
                        .catch(() => {})
                    }
                  >
                    Mark Sold
                  </button>
                  <button
                    className="btn btn-outline-danger btn-sm rounded-pill"
                    onClick={() => {
                      if (confirm("Delete this listing?"))
                        void deleteItem(String(item.id))
                          .then(load)
                          .catch(() => {});
                    }}
                  >
                    Delete
                  </button>
                </div>
              </div>
            </div>
          </div>
        ))}
      </div>
      {items && items.totalPages > 1 && (
        <div className="d-flex gap-3 mt-4">
          <button
            className="btn btn-outline-dark"
            disabled={page === 0}
            onClick={() => setPage(page - 1)}
          >
            Previous
          </button>
          <span>
            Page {page + 1} of {items.totalPages}
          </span>
          <button
            className="btn btn-outline-dark"
            disabled={items.last}
            onClick={() => setPage(page + 1)}
          >
            Next
          </button>
        </div>
      )}
    </div>
  );
}

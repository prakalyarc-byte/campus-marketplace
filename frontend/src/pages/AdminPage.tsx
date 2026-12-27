import { useEffect, useState } from "react";
import api from "../api/client";
import type { Item, PageResponse } from "../types";
export default function AdminPage() {
  const [data, setData] = useState<PageResponse<Item> | null>(null);
  const [page, setPage] = useState(0);
  const [error, setError] = useState(false);
  const load = () =>
    api
      .get<PageResponse<Item>>("/admin/items", { params: { page } })
      .then((r) => setData(r.data))
      .catch(() => setError(true));
  useEffect(() => {
    void load();
  }, [page]);
  return (
    <section className="container py-5">
      <h1>Listing moderation</h1>
      <p className="text-muted">
        Review marketplace listings and remove inappropriate content.
      </p>
      {error ? (
        <div className="alert alert-warning">
          This area is restricted to the configured administrator.
        </div>
      ) : !data ? (
        <p>Loading…</p>
      ) : (
        <>
          {data.content.map((item) => (
            <article className="card p-3 mb-3" key={item.id}>
              <div className="d-flex justify-content-between gap-3 flex-wrap">
                <div>
                  <a href={`/items/${item.id}`}>{item.title}</a>
                  <p className="mb-0 small">
                    {item.sellerName} · {item.status}
                  </p>
                </div>
                <button
                  className="btn btn-outline-danger"
                  onClick={() => {
                    if (confirm("Permanently remove this listing?"))
                      void api
                        .delete(`/admin/items/${item.id}`)
                        .then(load)
                        .catch(() => {});
                  }}
                >
                  Remove listing
                </button>
              </div>
            </article>
          ))}
          {!data.content.length && <p>No listings to review.</p>}
          <div className="d-flex gap-3">
            <button
              className="btn btn-outline-dark"
              disabled={!page}
              onClick={() => setPage(page - 1)}
            >
              Previous
            </button>
            <span>Page {page + 1}</span>
            <button
              className="btn btn-outline-dark"
              disabled={data.last}
              onClick={() => setPage(page + 1)}
            >
              Next
            </button>
          </div>
        </>
      )}
    </section>
  );
}

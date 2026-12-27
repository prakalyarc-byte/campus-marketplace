import { Link } from "react-router-dom";
import { useEffect, useState } from "react";
import { searchItems } from "../api/catalog";
import ItemCard from "../components/ItemCard";
import type { Item } from "../types";
export default function HomePage() {
  const [items, setItems] = useState<Item[]>([]);
  useEffect(() => {
    void searchItems({ size: 4 })
      .then((data) => setItems(data.content))
      .catch(() => {});
  }, []);
  return (
    <>
      <section className="hero-section">
        <div className="container py-5">
          <div className="row align-items-center g-5 py-4">
            <div className="col-lg-7">
              <span className="eyebrow">Good finds. Right on campus.</span>
              <h1 className="display-4 fw-bold mt-3 mb-4">
                Your next essential.
                <br />
                Someone else's great find.
              </h1>
              <p className="lead text-secondary mb-4">
                From the textbook you need to the desk you have outgrown. Buy,
                sell, and give useful things a second life, closer to home.
              </p>
              <div className="d-flex gap-3 flex-wrap">
                <Link to="/browse" className="btn btn-dark btn-lg">
                  Explore marketplace &rarr;
                </Link>
                <Link
                  to="/listings/new"
                  className="btn btn-outline-dark btn-lg"
                >
                  Start selling
                </Link>
              </div>
              <p className="small text-muted mt-4">
                Books &middot; Electronics &middot; Furniture &middot; Cycles &middot; Hostel essentials
              </p>
            </div>
            <div className="col-lg-5">
              <div className="hero-panel p-4 p-md-5">
                <span className="eyebrow">The campus circular</span>
                <div className="d-grid gap-3 mt-4">
                  <div className="stat-card">
                    <strong>Find it nearby.</strong>
                    <span>Search by category, keyword, and budget.</span>
                  </div>
                  <div className="stat-card">
                    <strong>Pass it forward.</strong>
                    <span>List in minutes. Make room for what is next.</span>
                  </div>
                  <div className="stat-card">
                    <strong>Meet on campus.</strong>
                    <span>
                      Connect with your seller and arrange collection.
                    </span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>
      <section className="container py-5">
        <div className="d-flex justify-content-between align-items-center gap-3 mb-4">
          <div>
            <span className="eyebrow">Find your next essential</span>
            <h2 className="mt-2 mb-0">Fresh on the marketplace</h2>
          </div>
          <Link to="/browse" className="btn btn-outline-dark">
            Explore all &rarr;
          </Link>
        </div>
        <div className="row g-4">
          {items.length ? (
            items.map((item) => (
              <div className="col-sm-6 col-lg-3" key={item.id}>
                <ItemCard item={item} />
              </div>
            ))
          ) : (
            <div className="col-12">
              <div className="seller-panel p-4">
                A new semester starts with a good find.{" "}
                <Link to="/listings/new">Be the first to list an item.</Link>
              </div>
            </div>
          )}
        </div>
      </section>
    </>
  );
}

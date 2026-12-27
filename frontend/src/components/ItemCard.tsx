import { Link } from "react-router-dom";
import type { Item } from "../types";

export default function ItemCard({ item }: { item: Item }) {
  return (
    <div className="card marketplace-card h-100 border-0 shadow-sm">
      <img
        src={item.imageUrls[0] || "/placeholder.svg"}
        className="card-img-top marketplace-card-image"
        alt={item.title}
      />
      <div className="card-body d-flex flex-column">
        <span className="badge rounded-pill text-bg-light align-self-start mb-2">
          {item.categoryName}{item.status === "SOLD" && " / Sold"}
        </span>
        <h5 className="card-title fw-semibold">{item.title}</h5>
        <p className="card-text text-muted small flex-grow-1">
          {item.description}
        </p>
        <div className="d-flex justify-content-between align-items-center">
          <strong className="price-tag">₹{item.price.toFixed(0)}</strong>
          <Link
            to={`/items/${item.id}`}
            className="btn btn-sm btn-outline-dark rounded-pill"
          >
            View
          </Link>
        </div>
      </div>
    </div>
  );
}

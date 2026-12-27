import { useEffect, useState } from "react";
import ItemCard from "../components/ItemCard";
import SearchBar from "../components/SearchBar";
import { fetchCategories, searchItems } from "../api/catalog";
import type { Category, Item, PageResponse } from "../types";

export default function BrowsePage() {
  const [items, setItems] = useState<PageResponse<Item> | null>(null);
  const [categories, setCategories] = useState<Category[]>([]);
  const [title, setTitle] = useState("");
  const [keyword, setKeyword] = useState("");
  const [selectedCategory, setSelectedCategory] = useState("");
  const [minPrice, setMinPrice] = useState("");
  const [maxPrice, setMaxPrice] = useState("");
  const [sort, setSort] = useState("newest");
  const [page, setPage] = useState(0);
  const [failed, setFailed] = useState(false);

  const load = async (nextPage = page) => {
    setFailed(false);
    try {
      const [catalog, categoryData] = await Promise.all([
        searchItems({
          title: title || undefined,
          keyword: keyword || undefined,
          categoryId: selectedCategory || undefined,
          minPrice: minPrice || undefined,
          maxPrice: maxPrice || undefined,
          sort,
          page: nextPage,
          size: 12,
        }),
        categories.length === 0
          ? fetchCategories()
          : Promise.resolve(categories),
      ]);
      setItems(catalog);
      setCategories(categoryData);
    } catch {
      setFailed(true);
    }
  };

  useEffect(() => {
    void load().catch(() => {});
  }, [page, sort]);

  const applyFilters = () => {
    setPage(0);
    void load(0).catch(() => {});
  };

  return (
    <section className="container py-4">
      <div className="market-toolbar mb-4 p-3 p-md-4 shadow-sm">
        <div className="row g-3 align-items-end">
          <div className="col-lg-4">
            <label className="form-label">Keyword</label>
            <SearchBar
              value={keyword}
              onChange={setKeyword}
              onSubmit={applyFilters}
            />
          </div>
          <div className="col-lg-3">
            <label className="form-label">Title</label>
            <input
              className="form-control"
              aria-label="Search by title"
              placeholder="Search by title"
              value={title}
              onChange={(e) => setTitle(e.target.value)}
            />
          </div>
          <div className="col-md-4 col-lg-2">
            <label className="form-label">Category</label>
            <select
              className="form-select"
              aria-label="Category"
              value={selectedCategory}
              onChange={(e) => setSelectedCategory(e.target.value)}
            >
              <option value="">All categories</option>
              {categories.map((category) => (
                <option key={category.id} value={category.id}>
                  {category.name}
                </option>
              ))}
            </select>
          </div>
          <div className="col-md-2 col-lg-1">
            <label className="form-label">Min</label>
            <input
              className="form-control"
              type="number"
              aria-label="Minimum price"
              min="0"
              placeholder="0"
              value={minPrice}
              onChange={(e) => setMinPrice(e.target.value)}
            />
          </div>
          <div className="col-md-2 col-lg-1">
            <label className="form-label">Max</label>
            <input
              className="form-control"
              type="number"
              aria-label="Maximum price"
              min="0"
              placeholder="9999"
              value={maxPrice}
              onChange={(e) => setMaxPrice(e.target.value)}
            />
          </div>
          <div className="col-md-4 col-lg-3">
            <label className="form-label">Sort</label>
            <select
              className="form-select"
              aria-label="Sort"
              value={sort}
              onChange={(e) => setSort(e.target.value)}
            >
              <option value="newest">Newest</option>
              <option value="price_asc">Price: Low to High</option>
              <option value="price_desc">Price: High to Low</option>
            </select>
          </div>
          <div className="col-lg-2 d-grid">
            <button className="btn btn-dark" onClick={applyFilters}>
              Apply
            </button>
          </div>
        </div>
      </div>
      {failed && (
        <div className="alert alert-warning">
          Could not load the marketplace.{" "}
          <button
            className="btn btn-sm btn-outline-dark"
            onClick={() => void load()}
          >
            Try again
          </button>
        </div>
      )}
      {!items && !failed && <p role="status">Loading marketplace…</p>}
      {items && !items.content.length && (
        <p className="text-muted">
          No items match your search. Try a different category or price range.
        </p>
      )}
      <div className="row g-4">
        {items?.content.map((item) => (
          <div key={item.id} className="col-sm-6 col-lg-4 col-xl-3">
            <ItemCard item={item} />
          </div>
        ))}
      </div>
      {items && items.totalPages > 1 && (
        <div className="d-flex justify-content-center gap-2 mt-4">
          <button
            className="btn btn-outline-dark"
            disabled={page === 0}
            onClick={() => setPage(page - 1)}
          >
            Previous
          </button>
          <span className="align-self-center">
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
    </section>
  );
}

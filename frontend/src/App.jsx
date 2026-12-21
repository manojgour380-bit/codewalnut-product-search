import { useEffect, useState } from 'react';
import { fetchCategories, searchProducts } from './api.js';

const PAGE_SIZE = 8;
const initialFilters = { q: '', category: '', minPrice: '', maxPrice: '', inStock: false, sort: 'name' };

export default function App() {
  const [filters, setFilters] = useState(initialFilters);
  const [submitted, setSubmitted] = useState(initialFilters);
  const [page, setPage] = useState(0);
  const [categories, setCategories] = useState([]);
  const [result, setResult] = useState(null);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    fetchCategories().then(setCategories).catch(() => setCategories([]));
  }, []);

  useEffect(() => {
    let cancelled = false;
    setLoading(true);
    setError('');
    searchProducts({
      ...submitted,
      inStock: submitted.inStock ? 'true' : '',
      page,
      size: PAGE_SIZE,
    })
      .then((data) => !cancelled && setResult(data))
      .catch((err) => !cancelled && setError(err.message))
      .finally(() => !cancelled && setLoading(false));
    return () => {
      cancelled = true;
    };
  }, [submitted, page]);

  const update = (field) => (event) => {
    const value = event.target.type === 'checkbox' ? event.target.checked : event.target.value;
    setFilters((current) => ({ ...current, [field]: value }));
  };

  const onSubmit = (event) => {
    event.preventDefault();
    setPage(0);
    setSubmitted(filters);
  };

  const onReset = () => {
    setFilters(initialFilters);
    setPage(0);
    setSubmitted(initialFilters);
  };

  return (
    <main className="container">
      <h1>Product Search</h1>

      <form className="filters" onSubmit={onSubmit} role="search">
        <input
          type="search"
          aria-label="Search products"
          placeholder="Search by name or description"
          value={filters.q}
          onChange={update('q')}
        />
        <select aria-label="Category" value={filters.category} onChange={update('category')}>
          <option value="">All categories</option>
          {categories.map((c) => (
            <option key={c} value={c}>
              {c}
            </option>
          ))}
        </select>
        <input
          type="number"
          min="0"
          step="0.01"
          aria-label="Minimum price"
          placeholder="Min price"
          value={filters.minPrice}
          onChange={update('minPrice')}
        />
        <input
          type="number"
          min="0"
          step="0.01"
          aria-label="Maximum price"
          placeholder="Max price"
          value={filters.maxPrice}
          onChange={update('maxPrice')}
        />
        <label className="checkbox">
          <input type="checkbox" checked={filters.inStock} onChange={update('inStock')} />
          In stock only
        </label>
        <select aria-label="Sort" value={filters.sort} onChange={update('sort')}>
          <option value="name">Name</option>
          <option value="price_asc">Price: low to high</option>
          <option value="price_desc">Price: high to low</option>
        </select>
        <button type="submit">Search</button>
        <button type="button" onClick={onReset}>
          Reset
        </button>
      </form>

      {error && <p role="alert" className="error">{error}</p>}
      {loading && <p>Loading…</p>}

      {result && !error && (
        <>
          <p className="summary">{result.totalItems} product(s) found</p>
          {result.items.length === 0 ? (
            <p>No products match your search.</p>
          ) : (
            <ul className="results">
              {result.items.map((product) => (
                <li key={product.id} className="card">
                  <h2>{product.name}</h2>
                  <p>{product.description}</p>
                  <p className="meta">
                    <span>{product.category}</span>
                    <strong>${Number(product.price).toFixed(2)}</strong>
                    <span className={product.inStock ? 'stock' : 'stock out'}>
                      {product.inStock ? 'In stock' : 'Out of stock'}
                    </span>
                  </p>
                </li>
              ))}
            </ul>
          )}
          {result.totalPages > 1 && (
            <nav className="pager" aria-label="Pagination">
              <button type="button" disabled={page === 0} onClick={() => setPage(page - 1)}>
                Previous
              </button>
              <span>
                Page {page + 1} of {result.totalPages}
              </span>
              <button
                type="button"
                disabled={page + 1 >= result.totalPages}
                onClick={() => setPage(page + 1)}
              >
                Next
              </button>
            </nav>
          )}
        </>
      )}
    </main>
  );
}

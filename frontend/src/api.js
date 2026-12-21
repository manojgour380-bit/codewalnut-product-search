export async function searchProducts(params) {
  const query = new URLSearchParams();
  Object.entries(params).forEach(([key, value]) => {
    if (value !== '' && value !== null && value !== undefined) {
      query.set(key, value);
    }
  });
  const response = await fetch(`/api/products/search?${query}`);
  if (!response.ok) {
    throw new Error(`Search failed (${response.status})`);
  }
  return response.json();
}

export async function fetchCategories() {
  const response = await fetch('/api/products/categories');
  if (!response.ok) {
    throw new Error(`Could not load categories (${response.status})`);
  }
  return response.json();
}

import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { afterEach, beforeEach, expect, test, vi } from 'vitest';
import App from './App.jsx';

const page = (items) => ({ items, page: 0, size: 8, totalItems: items.length, totalPages: 1 });
const toothbrush = {
  id: 1,
  name: 'Bamboo Toothbrush',
  description: 'Soft bristles',
  category: 'Personal Care',
  price: 3.99,
  inStock: true,
};

beforeEach(() => {
  global.fetch = vi.fn((url) => {
    if (url.startsWith('/api/products/categories')) {
      return Promise.resolve({ ok: true, json: () => Promise.resolve(['Kitchen', 'Personal Care']) });
    }
    const q = new URL(url, 'http://localhost').searchParams.get('q');
    const items = q === 'nothing' ? [] : [toothbrush];
    return Promise.resolve({ ok: true, json: () => Promise.resolve(page(items)) });
  });
});

afterEach(() => {
  vi.restoreAllMocks();
});

test('shows results from the API on load', async () => {
  render(<App />);
  expect(await screen.findByText('Bamboo Toothbrush')).toBeInTheDocument();
  expect(screen.getByText('$3.99')).toBeInTheDocument();
});

test('sends the search term and shows an empty state', async () => {
  render(<App />);
  await screen.findByText('Bamboo Toothbrush');

  await userEvent.type(screen.getByLabelText('Search products'), 'nothing');
  await userEvent.click(screen.getByRole('button', { name: 'Search' }));

  expect(await screen.findByText('No products match your search.')).toBeInTheDocument();
  await waitFor(() =>
    expect(global.fetch).toHaveBeenCalledWith(expect.stringContaining('q=nothing')),
  );
});

test('shows an error when the API fails', async () => {
  global.fetch = vi.fn(() => Promise.resolve({ ok: false, status: 500, json: () => Promise.resolve([]) }));
  render(<App />);
  expect(await screen.findByRole('alert')).toHaveTextContent('Search failed (500)');
});

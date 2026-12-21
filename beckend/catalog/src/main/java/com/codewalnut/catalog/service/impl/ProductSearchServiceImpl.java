package com.codewalnut.catalog.service.impl;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;

import com.codewalnut.catalog.dto.ProductPageResponse;
import com.codewalnut.catalog.dto.ProductResponse;
import com.codewalnut.catalog.dto.ProductSearchRequest;
import com.codewalnut.catalog.exception.InvalidSearchException;
import com.codewalnut.catalog.model.Product;
import com.codewalnut.catalog.repository.ProductRepository;
import com.codewalnut.catalog.service.ProductSearchService;

/** Filtering, sorting and paging rules for product search. */
@Service
public class ProductSearchServiceImpl implements ProductSearchService {

	public static final int MAX_PAGE_SIZE = 50;

	private final ProductRepository repository;

	public ProductSearchServiceImpl(ProductRepository repository) {
		this.repository = repository;
	}

	@Override
	public ProductPageResponse search(ProductSearchRequest request) {
		validate(request);
		Comparator<Product> order = comparatorFor(request.sort());

		String needle = request.q() == null ? "" : request.q().trim().toLowerCase(Locale.ROOT);
		String category = request.category() == null ? "" : request.category().trim();
		BigDecimal minPrice = request.minPrice();
		BigDecimal maxPrice = request.maxPrice();
		Boolean inStock = request.inStock();

		List<Product> matches = repository.findAll().stream()
				.filter(p -> needle.isEmpty() || p.name().toLowerCase(Locale.ROOT).contains(needle)
						|| p.description().toLowerCase(Locale.ROOT).contains(needle))
				.filter(p -> category.isEmpty() || p.category().equalsIgnoreCase(category))
				.filter(p -> minPrice == null || p.price().compareTo(minPrice) >= 0)
				.filter(p -> maxPrice == null || p.price().compareTo(maxPrice) <= 0)
				.filter(p -> inStock == null || p.inStock() == inStock)
				.sorted(order)
				.toList();

		int page = request.page();
		int size = request.size();
		int total = matches.size();
		int from = (int) Math.min((long) page * size, total);
		int to = Math.min(from + size, total);
		int totalPages = (total + size - 1) / size;

		List<ProductResponse> items = matches.subList(from, to).stream().map(ProductResponse::from).toList();
		return new ProductPageResponse(items, page, size, total, totalPages);
	}

	@Override
	public List<String> categories() {
		return repository.findAll().stream().map(Product::category).distinct().sorted().toList();
	}

	private static void validate(ProductSearchRequest request) {
		if (request.page() < 0) {
			throw new InvalidSearchException("page must be 0 or greater");
		}
		if (request.size() < 1 || request.size() > MAX_PAGE_SIZE) {
			throw new InvalidSearchException("size must be between 1 and " + MAX_PAGE_SIZE);
		}
		if (request.minPrice() != null && request.maxPrice() != null
				&& request.minPrice().compareTo(request.maxPrice()) > 0) {
			throw new InvalidSearchException("minPrice must not be greater than maxPrice");
		}
	}

	private static Comparator<Product> comparatorFor(String sort) {
		String key = sort == null || sort.isBlank() ? "name" : sort.trim().toLowerCase(Locale.ROOT);
		Comparator<Product> byName = Comparator.comparing(p -> p.name().toLowerCase(Locale.ROOT));
		return switch (key) {
			case "name" -> byName;
			case "price_asc" -> Comparator.comparing(Product::price).thenComparing(byName);
			case "price_desc" -> Comparator.comparing(Product::price).reversed().thenComparing(byName);
			default -> throw new InvalidSearchException("sort must be one of: name, price_asc, price_desc");
		};
	}
}

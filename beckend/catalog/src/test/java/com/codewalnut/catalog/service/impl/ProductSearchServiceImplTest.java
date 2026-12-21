package com.codewalnut.catalog.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.codewalnut.catalog.dto.ProductPageResponse;
import com.codewalnut.catalog.dto.ProductResponse;
import com.codewalnut.catalog.dto.ProductSearchRequest;
import com.codewalnut.catalog.exception.InvalidSearchException;
import com.codewalnut.catalog.repository.InMemoryProductRepository;
import com.codewalnut.catalog.service.ProductSearchService;

class ProductSearchServiceImplTest {

	private final ProductSearchService service = new ProductSearchServiceImpl(new InMemoryProductRepository());

	private static ProductSearchRequest request(String q, String category, String min, String max, Boolean inStock,
			String sort, Integer page, Integer size) {
		return new ProductSearchRequest(q, category, min == null ? null : new BigDecimal(min),
				max == null ? null : new BigDecimal(max), inStock, sort, page, size);
	}

	@Test
	void matchesNameAndDescriptionCaseInsensitively() {
		ProductPageResponse result = service.search(request("BAMBOO", null, null, null, null, null, null, null));

		assertThat(result.items()).extracting(ProductResponse::name)
				.containsExactly("Bamboo Cutlery Set", "Bamboo Toothbrush");
	}

	@Test
	void combinesCategoryPriceAndStockFilters() {
		ProductPageResponse result = service.search(request(null, "kitchen", "10", "25", true, "price_asc", 0, 10));

		assertThat(result.items()).extracting(ProductResponse::name)
				.containsExactly("Beeswax Food Wraps", "Stainless Steel Water Bottle");
	}

	@Test
	void sortsByPriceDescending() {
		ProductPageResponse result = service.search(request(null, null, null, null, null, "price_desc", 0, 3));

		assertThat(result.items()).extracting(ProductResponse::price)
				.containsExactly(new BigDecimal("58.00"), new BigDecimal("49.00"), new BigDecimal("39.90"));
	}

	@Test
	void appliesDefaultPageAndSize() {
		ProductPageResponse result = service.search(request(null, null, null, null, null, null, null, null));

		assertThat(result.page()).isZero();
		assertThat(result.size()).isEqualTo(ProductSearchRequest.DEFAULT_PAGE_SIZE);
		assertThat(result.items()).hasSize(10);
	}

	@Test
	void paginates() {
		ProductPageResponse first = service.search(request(null, null, null, null, null, null, 0, 8));
		ProductPageResponse last = service.search(request(null, null, null, null, null, null, 2, 8));

		assertThat(first.totalItems()).isEqualTo(20);
		assertThat(first.totalPages()).isEqualTo(3);
		assertThat(first.items()).hasSize(8);
		assertThat(last.items()).hasSize(4);
	}

	@Test
	void pageBeyondEndReturnsEmptyItems() {
		ProductPageResponse result = service.search(request(null, null, null, null, null, null, 99, 10));

		assertThat(result.items()).isEmpty();
		assertThat(result.totalItems()).isEqualTo(20);
	}

	@Test
	void rejectsInvalidInput() {
		assertThatThrownBy(() -> service.search(request(null, null, "9", "1", null, null, 0, 10)))
				.isInstanceOf(InvalidSearchException.class);
		assertThatThrownBy(() -> service.search(request(null, null, null, null, null, "bogus", 0, 10)))
				.isInstanceOf(InvalidSearchException.class);
		assertThatThrownBy(() -> service.search(request(null, null, null, null, null, null, -1, 10)))
				.isInstanceOf(InvalidSearchException.class);
		assertThatThrownBy(() -> service.search(request(null, null, null, null, null, null, 0, 500)))
				.isInstanceOf(InvalidSearchException.class);
	}
}

package com.codewalnut.catalog.dto;

import java.math.BigDecimal;

/**
 * Search criteria bound from query parameters. Every field is optional; {@code page} defaults to 0,
 * {@code size} to 10 and {@code sort} to {@code name}.
 */
public record ProductSearchRequest(
		String q,
		String category,
		BigDecimal minPrice,
		BigDecimal maxPrice,
		Boolean inStock,
		String sort,
		Integer page,
		Integer size) {

	public static final int DEFAULT_PAGE_SIZE = 10;

	public ProductSearchRequest {
		if (page == null) {
			page = 0;
		}
		if (size == null) {
			size = DEFAULT_PAGE_SIZE;
		}
	}
}

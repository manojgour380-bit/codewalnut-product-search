package com.codewalnut.catalog.dto;

import java.util.List;

/** One page of search results. */
public record ProductPageResponse(
		List<ProductResponse> items,
		int page,
		int size,
		long totalItems,
		int totalPages) {
}

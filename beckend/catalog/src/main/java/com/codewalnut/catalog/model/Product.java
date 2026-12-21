package com.codewalnut.catalog.model;

import java.math.BigDecimal;

/** Domain model for a catalog product. */
public record Product(
		long id,
		String name,
		String description,
		String category,
		BigDecimal price,
		boolean inStock) {
}

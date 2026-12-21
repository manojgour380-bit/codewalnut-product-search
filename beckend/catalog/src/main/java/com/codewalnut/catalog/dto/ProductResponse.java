package com.codewalnut.catalog.dto;

import java.math.BigDecimal;

import com.codewalnut.catalog.model.Product;

/** API representation of a product. */
public record ProductResponse(
		long id,
		String name,
		String description,
		String category,
		BigDecimal price,
		boolean inStock) {

	public static ProductResponse from(Product product) {
		return new ProductResponse(product.id(), product.name(), product.description(), product.category(),
				product.price(), product.inStock());
	}
}

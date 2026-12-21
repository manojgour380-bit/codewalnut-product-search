package com.codewalnut.catalog.service;

import java.util.List;

import com.codewalnut.catalog.dto.ProductPageResponse;
import com.codewalnut.catalog.dto.ProductSearchRequest;

/** Product search operations. */
public interface ProductSearchService {

	/**
	 * Searches products by the given criteria.
	 *
	 * @throws com.codewalnut.catalog.exception.InvalidSearchException if the criteria are invalid
	 */
	ProductPageResponse search(ProductSearchRequest request);

	/** Returns the distinct product categories, sorted alphabetically. */
	List<String> categories();
}

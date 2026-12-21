package com.codewalnut.catalog.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.codewalnut.catalog.exception.GlobalExceptionHandler;
import com.codewalnut.catalog.repository.InMemoryProductRepository;
import com.codewalnut.catalog.service.impl.ProductSearchServiceImpl;

class ProductControllerTest {

	private final MockMvc mvc = MockMvcBuilders
			.standaloneSetup(new ProductController(new ProductSearchServiceImpl(new InMemoryProductRepository())))
			.setControllerAdvice(new GlobalExceptionHandler())
			.build();

	@Test
	void searchReturnsPagedJson() throws Exception {
		mvc.perform(get("/api/products/search").param("q", "bag").param("size", "5"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalItems").value(2))
				.andExpect(jsonPath("$.size").value(5))
				.andExpect(jsonPath("$.items[0].name").value("Organic Cotton Tote Bag"));
	}

	@Test
	void invalidPriceRangeReturnsProblemDetail() throws Exception {
		mvc.perform(get("/api/products/search").param("minPrice", "50").param("maxPrice", "10"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.detail").value("minPrice must not be greater than maxPrice"));
	}

	@Test
	void categoriesAreListed() throws Exception {
		mvc.perform(get("/api/products/categories"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0]").value("Accessories"));
	}
}

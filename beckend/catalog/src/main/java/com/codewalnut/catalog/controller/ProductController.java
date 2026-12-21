package com.codewalnut.catalog.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.codewalnut.catalog.dto.ProductPageResponse;
import com.codewalnut.catalog.dto.ProductSearchRequest;
import com.codewalnut.catalog.service.ProductSearchService;

@RestController
@RequestMapping("/api/products")
public class ProductController {

	private final ProductSearchService service;

	public ProductController(ProductSearchService service) {
		this.service = service;
	}

	@GetMapping("/search")
	public ProductPageResponse search(@ModelAttribute ProductSearchRequest request) {
		return service.search(request);
	}

	@GetMapping("/categories")
	public List<String> categories() {
		return service.categories();
	}
}

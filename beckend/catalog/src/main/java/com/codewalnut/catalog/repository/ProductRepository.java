package com.codewalnut.catalog.repository;

import java.util.List;

import com.codewalnut.catalog.model.Product;

/** Data access for products. */
public interface ProductRepository {

	List<Product> findAll();
}

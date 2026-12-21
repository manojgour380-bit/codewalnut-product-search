package com.codewalnut.catalog.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.codewalnut.catalog.model.Product;

/** In-memory catalog seeded with sample data, so the app runs without a database. */
@Repository
public class InMemoryProductRepository implements ProductRepository {

	private final List<Product> products = List.of(
			p(1, "Bamboo Toothbrush", "Biodegradable handle with soft bristles", "Personal Care", "3.99", true),
			p(2, "Organic Cotton Tote Bag", "Reusable shopping bag made from organic cotton", "Accessories", "12.50", true),
			p(3, "Stainless Steel Water Bottle", "Insulated bottle keeps drinks cold for 24 hours", "Kitchen", "24.00", true),
			p(4, "Solar Powered Charger", "Portable charger for phones and tablets", "Electronics", "39.90", false),
			p(5, "Beeswax Food Wraps", "Reusable alternative to plastic wrap, set of 3", "Kitchen", "14.25", true),
			p(6, "Recycled Paper Notebook", "A5 notebook with 100% recycled pages", "Stationery", "5.75", true),
			p(7, "Compost Bin", "Countertop bin with charcoal filter", "Home & Garden", "29.99", true),
			p(8, "LED Desk Lamp", "Energy efficient lamp with adjustable brightness", "Electronics", "34.50", true),
			p(9, "Hemp Yoga Mat", "Non-slip natural fibre mat", "Fitness", "58.00", false),
			p(10, "Reusable Produce Bags", "Mesh bags for fruit and vegetables, pack of 5", "Kitchen", "9.99", true),
			p(11, "Natural Soy Candle", "Hand poured candle with cedar scent", "Home & Garden", "16.00", true),
			p(12, "Shampoo Bar", "Plastic free shampoo bar for all hair types", "Personal Care", "7.50", true),
			p(13, "Bamboo Cutlery Set", "Travel cutlery set with carry pouch", "Kitchen", "11.00", false),
			p(14, "Seed Starter Kit", "Grow herbs at home with biodegradable pots", "Home & Garden", "19.95", true),
			p(15, "Recycled Glass Tumbler Set", "Set of four tumblers made from recycled glass", "Kitchen", "27.00", true),
			p(16, "Organic Cotton T-Shirt", "Fair trade crew neck t-shirt", "Clothing", "22.00", true),
			p(17, "Wireless Earbuds", "Bluetooth earbuds with charging case", "Electronics", "49.00", true),
			p(18, "Linen Apron", "Durable apron for cooking and gardening", "Clothing", "26.50", true),
			p(19, "Cork Yoga Block", "Sustainably harvested cork block", "Fitness", "18.00", true),
			p(20, "Pencil Set", "Twelve graphite pencils from certified wood", "Stationery", "4.50", true));

	@Override
	public List<Product> findAll() {
		return products;
	}

	private static Product p(long id, String name, String description, String category, String price,
			boolean inStock) {
		return new Product(id, name, description, category, new BigDecimal(price), inStock);
	}
}

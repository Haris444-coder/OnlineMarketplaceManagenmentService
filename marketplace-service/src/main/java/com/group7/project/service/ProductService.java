package com.group7.project.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.group7.project.model.Product;
import com.group7.project.repository.OrderRepository;
import com.group7.project.repository.ProductRepository;
import com.group7.project.repository.SellerRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

//Group 7 Project - COMP303_001
//NAME: Haris Maleji
//STUDENT ID: 301480078
//Group Members: Haris Maleji, SIenna Halladeen, Parineet Kaur, Daniel Pagulong
//DATE: 2026-12-11

//this service class will handle the business logic related to products (this will also be similar to the seller service class, but for products)
@Service
public class ProductService {

	private final ProductRepository productRepository;
	private final SellerRepository sellerRepository;
	private final OrderRepository orderRepository;

	// constructor injection of the ProductRepository, SellerRepository, and
	// OrderRepository
	public ProductService(ProductRepository productRepository, SellerRepository sellerRepository,
			OrderRepository orderRepository) {

		this.productRepository = productRepository;
		this.sellerRepository = sellerRepository;
		this.orderRepository = orderRepository;
	}

	// this method checks whether the seller exists in the database
	private Mono<Void> validateSeller(String sellerId) {

		return sellerRepository.existsById(sellerId).flatMap(exists -> {

			if (!exists) {
				return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Seller does not exist"));
			}

			return Mono.empty();
		});
	}

	// this method automatically updates the product status based on stock
	private void updateStockStatus(Product product) {

		if (product.getStatus() == Product.Status.DISCONTINUED) {
			return;
		}

		if (product.getStock() == 0) {
			product.setStatus(Product.Status.OUT_OF_STOCK);
		} else {
			product.setStatus(Product.Status.AVAILABLE);
		}
	}

	// this method will retrieve all products from the database
	public Flux<Product> getAllProducts() {
		return productRepository.findAll();
	}

	// this method will retrieve a product by its ID
	public Mono<Product> getProductById(String id) {
		return productRepository.findById(id)
				.switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found")));
	}

	// this method will create a new product in the database
	public Mono<Product> createProduct(Product product) {

		product.setId(null);

		return validateSeller(product.getSellerId()).then(Mono.defer(() -> {

			updateStockStatus(product);

			return productRepository.save(product);
		}));
	}

	// this method will update an existing product in the database
	public Mono<Product> updateProduct(String id, Product updatedProduct) {
		return getProductById(id)
				.flatMap(existingProduct -> validateSeller(updatedProduct.getSellerId()).then(Mono.defer(() -> {
					existingProduct.setName(updatedProduct.getName());
					existingProduct.setDescription(updatedProduct.getDescription());
					existingProduct.setPrice(updatedProduct.getPrice());
					existingProduct.setStock(updatedProduct.getStock());
					existingProduct.setCategory(updatedProduct.getCategory());
					existingProduct.setImageUrl(updatedProduct.getImageUrl());
					existingProduct.setSellerId(updatedProduct.getSellerId());
					existingProduct.setStatus(updatedProduct.getStatus());
					// automatically updating the product status
					updateStockStatus(existingProduct);
					return productRepository.save(existingProduct);
				})));
	}

	// this method safely deletes a product
	public Mono<Void> deleteProduct(String id) {

		return getProductById(id).flatMap(product -> orderRepository.existsByProductId(id).flatMap(exists -> {

			if (exists) {
				return Mono.error(new ResponseStatusException(HttpStatus.CONFLICT,
						"Cannot delete product referenced by existing orders"));
			}

			return productRepository.delete(product);
		}));
	}

	// this method will retrieve all products belonging to a specific seller
	public Flux<Product> getProductsBySeller(String sellerId) {
		return productRepository.findBySellerId(sellerId);
	}

	// this method will retrieve all products that contain a specific name
	// (case-insensitive)
	public Flux<Product> getProductsByName(String name) {
		return productRepository.findByNameContainingIgnoreCase(name);
	}

	// this method will retrieve all products that belong to a specific category
	// (case-insensitive)
	public Flux<Product> getProductsByCategory(String category) {
		return productRepository.findByCategoryIgnoreCase(category);
	}

	// this method will retrieve all products that have stock less than or equal to
	// a specific value
	public Flux<Product> getProductsByStock(Integer stock) {
		return productRepository.findByStockLessThanEqual(stock);
	}
}

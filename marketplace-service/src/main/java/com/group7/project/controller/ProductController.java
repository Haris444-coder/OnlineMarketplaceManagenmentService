package com.group7.project.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.group7.project.dto.ProductRequest;
import com.group7.project.model.Product;
import com.group7.project.service.ProductService;

import jakarta.validation.Valid;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

//Group 7 Project - COMP303_001
//NAME: Haris Maleji
//STUDENT ID: 301480078
//Group Members: Haris Maleji, Sienna Halladeen, Parineet Kaur, Daniel Pagulong
//DATE: 2026-12-11

//this controller will handle HTTP requests related to products
@RestController
@RequestMapping("/api/products")
public class ProductController {

	private final ProductService productService;

	// constructor injection of the ProductService
	public ProductController(ProductService productService) {
		this.productService = productService;
	}

	// converting the product request DTO into a product model
	private Product convertToProduct(ProductRequest request) {

		Product product = new Product();
		product.setName(request.name());
		product.setDescription(request.description());
		product.setCategory(request.category());
		product.setPrice(request.price());
		product.setStock(request.stock());
		product.setImageUrl(request.imageUrl());
		product.setSellerId(request.sellerId());
		product.setStatus(request.status() == null ? Product.Status.AVAILABLE : request.status());
		return product;
	}

	// retrieving all products
	@GetMapping
	public Flux<Product> getAllProducts() {
		return productService.getAllProducts();
	}

	// retrieving a product by its ID
	@GetMapping("/{id}")
	public Mono<Product> getProductById(@PathVariable String id) {
		return productService.getProductById(id);
	}

	// creating a new product
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Mono<Product> createProduct(@Valid @RequestBody ProductRequest request) {
		return productService.createProduct(convertToProduct(request));
	}

	// updating an existing product
	@PutMapping("/{id}")
	public Mono<Product> updateProduct(@PathVariable String id, @Valid @RequestBody ProductRequest request) {

		return productService.getProductById(id).flatMap(existingProduct -> {
			Product product = convertToProduct(request);
			// preserving the existing status if none is provided
			if (request.status() == null) {
				product.setStatus(existingProduct.getStatus());
			}
			return productService.updateProduct(id, product);
		});
	}

	// deleting a product by its ID
	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public Mono<Void> deleteProduct(@PathVariable String id) {
		return productService.deleteProduct(id);
	}

	// retrieving all products belonging to a specific seller
	@GetMapping("/seller/{sellerId}")
	public Flux<Product> getProductsBySeller(@PathVariable String sellerId) {

		return productService.getProductsBySeller(sellerId);
	}

	// searching for products by their name
	@GetMapping("/search")
	public Flux<Product> getProductsByName(@RequestParam String name) {

		return productService.getProductsByName(name);
	}

	// retrieving products belonging to a specific category
	@GetMapping("/category/{category}")
	public Flux<Product> getProductsByCategory(@PathVariable String category) {

		return productService.getProductsByCategory(category);
	}

	// retrieving products with low stock
	@GetMapping("/low-stock")
	public Flux<Product> getProductsByStock(@RequestParam(defaultValue = "5") Integer stock) {

		if (stock < 0) {

			return Flux
					.error(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Stock threshold cannot be negative"));
		}

		return productService.getProductsByStock(stock);
	}
}

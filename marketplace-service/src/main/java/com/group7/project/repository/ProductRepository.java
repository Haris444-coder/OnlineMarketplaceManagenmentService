
package com.group7.project.repository;

import org.springframework.stereotype.Repository;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

import com.group7.project.model.Product;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

//Group 7 Project - COMP303_001
//NAME: Haris Maleji
//STUDENT ID: 301480078
//Group Members: Haris Maleji, Sienna Halladeen, Parineet Kaur, Daniel Pagulong
//DATE: 2026-12-12

//this repository handles database operations related to products
@Repository
public interface ProductRepository extends ReactiveMongoRepository<Product, String> {

	// retrieving products belonging to a specific seller
	Flux<Product> findBySellerId(String sellerId);

	// searching for products by name
	Flux<Product> findByNameContainingIgnoreCase(String name);

	// retrieving products by category
	Flux<Product> findByCategoryIgnoreCase(String category);

	// retrieving products based on stock quantity
	Flux<Product> findByStockLessThanEqual(Integer stock);

	// checking whether a seller has existing products
	Mono<Boolean> existsBySellerId(String sellerId);
}

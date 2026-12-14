package com.group7.project.repository;

import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;

import com.group7.project.model.Order;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

//Group 7 Project - COMP303_001
//NAME: Haris Maleji
//STUDENT ID: 301480078
//Group Members: Haris Maleji, Sienna Halladeen, Parineet Kaur, Daniel Pagulong
//DATE: 2026-12-12

//this repository handles database operations related to orders
@Repository
public interface OrderRepository extends ReactiveMongoRepository<Order, String> {

	// retrieving all orders belonging to a specific customer
	Flux<Order> findByCustomerId(String customerId);

	// checking whether a customer has existing orders
	Mono<Boolean> existsByCustomerId(String customerId);

	// checking whether a product is referenced by existing orders
	@Query(value = "{ 'items.productId': ?0 }", exists = true)
	Mono<Boolean> existsByProductId(String productId);
}

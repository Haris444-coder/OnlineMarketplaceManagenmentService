package com.group7.project.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.group7.project.dto.SellerRequest;
import com.group7.project.model.Seller;
import com.group7.project.service.SellerService;

import jakarta.validation.Valid;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

//Group 7 Project - COMP303_001
//NAME: Haris Maleji
//STUDENT ID: 301480078
//Group Members: Haris Maleji, Sienna Halladeen, Parineet Kaur, Daniel Pagulong
//DATE: 2026-12-11

//this controller will handle HTTP requests related to sellers
@RestController
@RequestMapping("/api/sellers")
public class SellerController {

	private final SellerService sellerService;

	// constructor injection of the SellerService
	public SellerController(SellerService sellerService) {
		this.sellerService = sellerService;
	}

	// converting the seller request DTO into a seller model
	private Seller convertToSeller(SellerRequest request) {

		Seller seller = new Seller();
		seller.setName(request.name());
		seller.setBusinessName(request.businessName());
		seller.setEmail(request.email());
		seller.setPhone(request.phone());
		seller.setBusinessAddress(request.businessAddress());
		seller.setStatus(request.status() == null ? Seller.Status.ACTIVE : request.status());
		return seller;
	}

	// retrieving all sellers
	@GetMapping
	public Flux<Seller> getAllSellers() {
		return sellerService.getAllSellers();
	}

	// retrieving a seller by their ID
	@GetMapping("/{id}")
	public Mono<Seller> getSellerById(@PathVariable String id) {
		return sellerService.getSellerById(id);
	}

	// creating a new seller
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Mono<Seller> createSeller(@Valid @RequestBody SellerRequest request) {
		Seller seller = convertToSeller(request);
		return sellerService.createSeller(seller);
	}

	// updating an existing seller
	@PutMapping("/{id}")
	public Mono<Seller> updateSeller(@PathVariable String id, @Valid @RequestBody SellerRequest request) {
		return sellerService.getSellerById(id).flatMap(existingSeller -> {
			Seller seller = convertToSeller(request);
			// preserving the existing status if none is provided
			if (request.status() == null) {
				seller.setStatus(existingSeller.getStatus());
			}
			return sellerService.updateSeller(id, seller);
		});
	}

	// deleting a seller by their ID
	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public Mono<Void> deleteSeller(@PathVariable String id) {
		return sellerService.deleteSeller(id);
	}
}

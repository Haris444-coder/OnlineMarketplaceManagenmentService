package com.group7.project.service;

import java.time.LocalDate;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.group7.project.model.Seller;
import com.group7.project.repository.ProductRepository;
import com.group7.project.repository.SellerRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

//Group 7 Project - COMP303_001
//NAME: Haris Maleji
//STUDENT ID: 301480078
//Group Members: Haris Maleji, SIenna Halladeen, Parineet Kaur, Daniel Pagulong
//DATE: 2026-12-11

//this service class handles the business logic related to sellers
@Service
public class SellerService {

	private final SellerRepository sellerRepository;
	private final ProductRepository productRepository;

	// constructor injection of the SellerRepository and ProductRepository
	public SellerService(SellerRepository sellerRepository, ProductRepository productRepository) {

		this.sellerRepository = sellerRepository;
		this.productRepository = productRepository;
	}

	// this method will retrieve all sellers from the database
	public Flux<Seller> getAllSellers() {
		return sellerRepository.findAll();
	}

	// this method will retrieve a seller by their ID
	public Mono<Seller> getSellerById(String id) {
		return sellerRepository.findById(id)
				.switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Seller not found")));
	}

	// this method will create a new seller in the database
	public Mono<Seller> createSeller(Seller seller) {
		seller.setId(null);
		seller.setRegistrationDate(LocalDate.now());
		seller.setStatus(Seller.Status.ACTIVE);
		return sellerRepository.save(seller);
	}

	// this method will update an existing seller in the database
	public Mono<Seller> updateSeller(String id, Seller updatedSeller) {
		return getSellerById(id).flatMap(existingSeller -> {
			existingSeller.setName(updatedSeller.getName());
			existingSeller.setBusinessName(updatedSeller.getBusinessName());
			existingSeller.setEmail(updatedSeller.getEmail());
			existingSeller.setPhone(updatedSeller.getPhone());
			existingSeller.setBusinessAddress(updatedSeller.getBusinessAddress());
			existingSeller.setStatus(updatedSeller.getStatus());

			return sellerRepository.save(existingSeller);
		});
	}

	// this method safely deletes a seller
	public Mono<Void> deleteSeller(String id) {
		return getSellerById(id).flatMap(seller -> productRepository.existsBySellerId(id).flatMap(exists -> {
			if (exists) {
				return Mono.error(new ResponseStatusException(HttpStatus.CONFLICT,
						"Cannot delete seller with existing products"));
			}
			return sellerRepository.delete(seller);
		}));
	}

}

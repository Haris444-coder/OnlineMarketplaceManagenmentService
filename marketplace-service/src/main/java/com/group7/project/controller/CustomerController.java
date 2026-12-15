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

import com.group7.project.dto.CustomerRequest;
import com.group7.project.model.Customer;
import com.group7.project.service.CustomerService;

import jakarta.validation.Valid;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

//Group 7 Project - COMP303_001
//NAME: Haris Maleji
//STUDENT ID: 301480078
//Group Members: Haris Maleji, Sienna Halladeen, Parineet Kaur, Daniel Pagulong
//DATE: 2026-12-11

//this controller will handle HTTP requests related to customers
@RestController
@RequestMapping("/api/customers")
public class CustomerController {

	private final CustomerService customerService;

	// constructor injection of the CustomerService
	public CustomerController(CustomerService customerService) {
		this.customerService = customerService;
	}

	// converting the customer request DTO into a customer model
	private Customer convertToCustomer(CustomerRequest request) {

		Customer customer = new Customer();
		customer.setFirstName(request.firstName());
		customer.setLastName(request.lastName());
		customer.setEmail(request.email());
		customer.setPhone(request.phone());
		customer.setAddress(request.address());
		customer.setCity(request.city());
		customer.setCountry(request.country());
		return customer;
	}

	// retrieving all customers
	@GetMapping
	public Flux<Customer> getAllCustomers() {
		return customerService.getAllCustomers();
	}

	// retrieving a customer by their ID
	@GetMapping("/{id}")
	public Mono<Customer> getCustomerById(@PathVariable String id) {
		return customerService.getCustomerById(id);
	}

	// creating a new customer
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Mono<Customer> createCustomer(@Valid @RequestBody CustomerRequest request) {
		return customerService.createCustomer(convertToCustomer(request));
	}

	// updating an existing customer
	@PutMapping("/{id}")
	public Mono<Customer> updateCustomer(@PathVariable String id, @Valid @RequestBody CustomerRequest request) {
		return customerService.updateCustomer(id, convertToCustomer(request));
	}

	// deleting a customer by their ID
	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public Mono<Void> deleteCustomer(@PathVariable String id) {
		return customerService.deleteCustomer(id);
	}
}

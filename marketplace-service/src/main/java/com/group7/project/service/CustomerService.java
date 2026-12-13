package com.group7.project.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.group7.project.model.Customer;
import com.group7.project.repository.CustomerRepository;
import com.group7.project.repository.OrderRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

//Group 7 Project - COMP303_001
//NAME: Haris Maleji
//STUDENT ID: 301480078
//Group Members: Haris Maleji, SIenna Halladeen, Parineet Kaur, Daniel Pagulong
//DATE: 2026-12-11

//this service class will handle the business logic related to customers (will be similar to the seller service class)
@Service
public class CustomerService {

	private final CustomerRepository customerRepository;
	private final OrderRepository orderRepository;

	// constructor injection of the CustomerRepository and OrderRepository
	public CustomerService(CustomerRepository customerRepository, OrderRepository orderRepository) {

		this.customerRepository = customerRepository;
		this.orderRepository = orderRepository;
	}

	// this method will retrieve all customers from the database
	public Flux<Customer> getAllCustomers() {
		return customerRepository.findAll();
	}

	// this method will retrieve a customer by their ID
	public Mono<Customer> getCustomerById(String id) {
		return customerRepository.findById(id)
				.switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found")));
	}

	// this method will create a new customer in the database
	public Mono<Customer> createCustomer(Customer customer) {
		customer.setId(null);
		return customerRepository.save(customer);
	}

	// this method will update an existing customer in the database
	public Mono<Customer> updateCustomer(String id, Customer updatedCustomer) {
		return getCustomerById(id).flatMap(existingCustomer -> {
			existingCustomer.setFirstName(updatedCustomer.getFirstName());
			existingCustomer.setLastName(updatedCustomer.getLastName());
			existingCustomer.setEmail(updatedCustomer.getEmail());
			existingCustomer.setPhone(updatedCustomer.getPhone());
			existingCustomer.setAddress(updatedCustomer.getAddress());
			existingCustomer.setCity(updatedCustomer.getCity());
			existingCustomer.setCountry(updatedCustomer.getCountry());
			return customerRepository.save(existingCustomer);
		});
	}

	// this method safely deletes a customer
	public Mono<Void> deleteCustomer(String id) {
		return getCustomerById(id).flatMap(customer -> orderRepository.existsByCustomerId(id).flatMap(exists -> {
			if (exists) {
				return Mono.error(new ResponseStatusException(HttpStatus.CONFLICT,
						"Cannot delete customer with existing orders"));
			}
			return customerRepository.delete(customer);
		}));
	}

}

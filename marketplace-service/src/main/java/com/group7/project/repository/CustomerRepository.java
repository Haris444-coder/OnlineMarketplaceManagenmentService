package com.group7.project.repository;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;

import com.group7.project.model.Customer;

//Group 7 Project - COMP303_001
//NAME: Haris Maleji
//STUDENT ID: 301480078
//Group Members: Haris Maleji, SIenna Halladeen, Parineet Kaur, Daniel Pagulong
//DATE: 2026-12-11

//this is the repository interface for the customer entity, which will be used to perform database operations related to customers
@Repository
public interface CustomerRepository extends ReactiveMongoRepository<Customer, String> {

}

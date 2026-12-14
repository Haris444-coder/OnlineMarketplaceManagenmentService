package com.group7.project.repository;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;

import com.group7.project.model.Seller;

//Group 7 Project - COMP303_001
//NAME: Haris Maleji
//STUDENT ID: 301480078
//Group Members: Haris Maleji, SIenna Halladeen, Parineet Kaur, Daniel Pagulong
//DATE: 2026-12-11

//this repository handles database operations for sellers
@Repository
public interface SellerRepository extends ReactiveMongoRepository<Seller, String> {

}

package com.group7.project.model;

import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

//Group 7 Project - COMP303_001
//NAME: Haris Maleji
//STUDENT ID: 301480078
//Group Members: Haris Maleji, SIenna Halladeen, Parineet Kaur, Daniel Pagulong
//DATE: 2026-12-11

//making this document a collection in the database with the name "sellers"
//because this class represents the sellers in the application
@Document(collection = "sellers")
public class Seller {

	// Defining the attributes of the seller class
	@Id
	private String id;

	@NotBlank
	private String name;

	@NotBlank
	private String businessName;

	@NotBlank
	@Email
	private String email;

	@NotBlank
	private String phone;

	@NotBlank
	private String businessAddress;

	private LocalDate registrationDate = LocalDate.now();

	@NotNull
	private Status status = Status.ACTIVE;

	// Possible seller statuses
	public enum Status {
		ACTIVE, INACTIVE
	}

	// Default constructor
	public Seller() {
	}

	// Parameterized constructor
	public Seller(String id, String name, String businessName, String email, String phone, String businessAddress,
			LocalDate registrationDate, Status status) {
		// initializing the attributes of the seller class
		this.id = id;
		this.name = name;
		this.businessName = businessName;
		this.email = email;
		this.phone = phone;
		this.businessAddress = businessAddress;
		this.registrationDate = registrationDate;
		this.status = status;
	}

	// Getters and setters
	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getBusinessName() {
		return businessName;
	}

	public void setBusinessName(String businessName) {
		this.businessName = businessName;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getBusinessAddress() {
		return businessAddress;
	}

	public void setBusinessAddress(String businessAddress) {
		this.businessAddress = businessAddress;
	}

	public LocalDate getRegistrationDate() {
		return registrationDate;
	}

	public void setRegistrationDate(LocalDate registrationDate) {
		this.registrationDate = registrationDate;
	}

	public Status getStatus() {
		return status;
	}

	public void setStatus(Status status) {
		this.status = status;
	}
}

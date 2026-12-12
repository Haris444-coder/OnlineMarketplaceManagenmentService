package com.group7.project.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

//Group 7 Project - COMP303_001
//NAME: Haris Maleji
//STUDENT ID: 301480078
//Group Members: Haris Maleji, Sienna Halladeen, Parineet Kaur, Daniel Pagulong
//DATE: 2026-12-12

//this DTO handles incoming customer information
public record CustomerRequest(

		@NotBlank(message = "First name is required") String firstName,

		@NotBlank(message = "Last name is required") String lastName,

		@NotBlank(message = "Email is required") @Email(message = "Invalid email address") String email,

		@NotBlank(message = "Phone number is required") String phone,

		@NotBlank(message = "Address is required") String address,

		@NotBlank(message = "City is required") String city,

		String country

) {
}
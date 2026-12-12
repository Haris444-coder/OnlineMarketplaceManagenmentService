package com.group7.project.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import com.group7.project.model.Seller;

//Group 7 Project - COMP303_001
//NAME: Haris Maleji
//STUDENT ID: 301480078
//Group Members: Haris Maleji, Sienna Halladeen, Parineet Kaur, Daniel Pagulong
//DATE: 2026-12-12

//this DTO handles incoming seller information
public record SellerRequest(

		@NotBlank(message = "Seller name is required") String name,

		@NotBlank(message = "Business name is required") String businessName,

		@NotBlank(message = "Email is required") @Email(message = "Invalid email address") String email,

		@NotBlank(message = "Phone number is required") String phone,

		@NotBlank(message = "Business address is required") String businessAddress,

		Seller.Status status

) {
}
package com.group7.project.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

//Group 7 Project - COMP303_001
//NAME: Haris Maleji
//STUDENT ID: 301480078
//Group Members: Haris Maleji, Sienna Halladeen, Parineet Kaur, Daniel Pagulong
//DATE: 2026-12-12

//this DTO handles individual items within an order
public record OrderItemRequest(

		@NotBlank(message = "Product ID is required") String productId,

		@NotNull(message = "Quantity is required") @Positive(message = "Quantity must be greater than zero") Integer quantity

) {
}
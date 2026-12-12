package com.group7.project.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import com.group7.project.model.Product;

//Group 7 Project - COMP303_001
//NAME: Haris Maleji
//STUDENT ID: 301480078
//Group Members: Haris Maleji, Sienna Halladeen, Parineet Kaur, Daniel Pagulong
//DATE: 2026-12-12

//this DTO handles incoming product information
public record ProductRequest(

		@NotBlank(message = "Product name is required") String name,

		@NotBlank(message = "Description is required") String description,

		@NotBlank(message = "Category is required") String category,

		@NotNull(message = "Price is required") @PositiveOrZero(message = "Price cannot be negative") BigDecimal price,

		@NotNull(message = "Stock is required") @PositiveOrZero(message = "Stock cannot be negative") Integer stock,

		String imageUrl,

		@NotBlank(message = "Seller ID is required") String sellerId,

		Product.Status status

) {
}
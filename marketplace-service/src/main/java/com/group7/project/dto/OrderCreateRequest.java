package com.group7.project.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

//Group 7 Project - COMP303_001
//NAME: Haris Maleji
//STUDENT ID: 301480078
//Group Members: Haris Maleji, Sienna Halladeen, Parineet Kaur, Daniel Pagulong
//DATE: 2026-12-12

//this DTO handles the creation of new orders
public record OrderCreateRequest(

		@NotBlank(message = "Customer ID is required") String customerId,

		@NotEmpty(message = "Order must contain at least one product") List<@NotNull @Valid OrderItemRequest> items

) {
}
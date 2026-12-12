package com.group7.project.model;

import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

//Group 7 Project - COMP303_001
//Author: Haris Maleji
//STUDENT ID: 301480078
//Group Members: Haris Maleji, SIenna Halladeen, Parineet Kaur, Daniel Pagulong
//DATE: 2026-12-11

//making this document a collection in the database with the name "orders"
@Document(collection = "orders")
public class Order {

	// Defining the attributes of the order class
	@Id
	private String id;

	@NotBlank
	private String customerId;

	@NotEmpty
	@Valid
	private List<@NotNull OrderItem> items = new ArrayList<>();

	@Field(targetType = FieldType.DECIMAL128)
	private BigDecimal totalAmount = BigDecimal.ZERO;

	private LocalDate orderDate = LocalDate.now();

	private String shippingAddress;

	@NotNull
	private Status status = Status.PLACED;

	// Possible order statuses
	public enum Status {
		PLACED, PROCESSING, SHIPPED, DELIVERED, CANCELLED
	}

	// Default constructor
	public Order() {

	}

	// Parameterized constructor
	public Order(String id, String customerId, List<OrderItem> items, BigDecimal totalAmount, LocalDate orderDate,
			String shippingAddress, Status status) {
		// Initializing the attributes of the order class
		this.id = id;
		this.customerId = customerId;
		this.items = items;
		this.totalAmount = totalAmount;
		this.orderDate = orderDate;
		this.shippingAddress = shippingAddress;
		this.status = status;
	}

	// Getters and setters
	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getCustomerId() {
		return customerId;
	}

	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}

	public List<OrderItem> getItems() {
		return items;
	}

	public void setItems(List<OrderItem> items) {
		this.items = items;
	}

	public BigDecimal getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(BigDecimal totalAmount) {
		this.totalAmount = totalAmount;
	}

	public LocalDate getOrderDate() {
		return orderDate;
	}

	public void setOrderDate(LocalDate orderDate) {
		this.orderDate = orderDate;
	}

	public String getShippingAddress() {
		return shippingAddress;
	}

	public void setShippingAddress(String shippingAddress) {
		this.shippingAddress = shippingAddress;
	}

	public Status getStatus() {
		return status;
	}

	public void setStatus(Status status) {
		this.status = status;
	}
}

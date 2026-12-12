package com.group7.project.model;

import java.math.BigDecimal;

import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

//Group 7 Project - COMP303_001
//NAME: Haris Maleji
//STUDENT ID: 301480078
//Group Members: Haris Maleji, SIenna Halladeen, Parineet Kaur, Daniel Pagulong
//DATE: 2026-12-11

//this class represents an individual product purchased in an order
public class OrderItem {

	// Defining the attributes of the order item class
	@NotBlank
	private String productId;

	@NotNull
	@Positive
	private Integer quantity;

	@Field(targetType = FieldType.DECIMAL128)
	private BigDecimal unitPrice;

	@Field(targetType = FieldType.DECIMAL128)
	private BigDecimal subtotal;

	// Default constructor
	public OrderItem() {

	}

	// Parameterized constructor
	public OrderItem(String productId, Integer quantity, BigDecimal unitPrice, BigDecimal subtotal) {
		// Initializing the attributes of the order item class
		this.productId = productId;
		this.quantity = quantity;
		this.unitPrice = unitPrice;
		this.subtotal = subtotal;
	}

	// Getters and setters
	public String getProductId() {
		return productId;
	}

	public void setProductId(String productId) {
		this.productId = productId;
	}

	public Integer getQuantity() {
		return quantity;
	}

	public void setQuantity(Integer quantity) {
		this.quantity = quantity;
	}

	public BigDecimal getUnitPrice() {
		return unitPrice;
	}

	public void setUnitPrice(BigDecimal unitPrice) {
		this.unitPrice = unitPrice;
	}

	public BigDecimal getSubtotal() {
		return subtotal;
	}

	public void setSubtotal(BigDecimal subtotal) {
		this.subtotal = subtotal;
	}
}

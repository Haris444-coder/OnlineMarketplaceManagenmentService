package com.group7.project.model;

import java.math.BigDecimal;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

//Group 7 Project - COMP303_001
//NAME: Haris Maleji
//STUDENT ID: 301480078
//Group Members: Haris Maleji, SIenna Halladeen, Parineet Kaur, Daniel Pagulong
//DATE: 2026-12-11

//making this document a collection in the database with the name "products"
@Document(collection = "products")
public class Product {

	// Defining the attributes of the product class
	@Id
	private String id;

	@NotBlank
	private String name;

	@NotBlank
	private String description;

	@NotBlank
	private String category;

	@NotNull
	@PositiveOrZero
	@Field(targetType = FieldType.DECIMAL128)
	private BigDecimal price;

	@NotNull
	@PositiveOrZero
	private Integer stock;

	private String imageUrl;

	@NotBlank
	private String sellerId;

	@NotNull
	private Status status = Status.AVAILABLE;

	// Possible product statuses
	public enum Status {
		AVAILABLE, OUT_OF_STOCK, DISCONTINUED
	}

	// Default constructor
	public Product() {

	}

	// Parameterized constructor
	public Product(String id, String name, String description, String category, BigDecimal price, Integer stock,
			String imageUrl, String sellerId, Status status) {
		// Initializing the attributes of the product class
		this.id = id;
		this.name = name;
		this.description = description;
		this.category = category;
		this.price = price;
		this.stock = stock;
		this.imageUrl = imageUrl;
		this.sellerId = sellerId;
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

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public void setPrice(BigDecimal price) {
		this.price = price;
	}

	public Integer getStock() {
		return stock;
	}

	public void setStock(Integer stock) {
		this.stock = stock;
	}

	public String getImageUrl() {
		return imageUrl;
	}

	public void setImageUrl(String imageUrl) {
		this.imageUrl = imageUrl;
	}

	public String getSellerId() {
		return sellerId;
	}

	public void setSellerId(String sellerId) {
		this.sellerId = sellerId;
	}

	public Status getStatus() {
		return status;
	}

	public void setStatus(Status status) {
		this.status = status;
	}
}

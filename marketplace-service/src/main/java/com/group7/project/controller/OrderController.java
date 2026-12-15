package com.group7.project.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.group7.project.dto.OrderCreateRequest;
import com.group7.project.dto.OrderItemRequest;
import com.group7.project.dto.OrderUpdateRequest;
import com.group7.project.model.Order;
import com.group7.project.model.OrderItem;
import com.group7.project.service.OrderService;

import jakarta.validation.Valid;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

//Group 7 Project - COMP303_001
//NAME: Haris Maleji
//STUDENT ID: 301480078
//Group Members: Haris Maleji, Sienna Halladeen, Parineet Kaur, Daniel Pagulong
//DATE: 2026-12-11

//this controller will handle HTTP requests related to orders
@RestController
@RequestMapping("/api/orders")
public class OrderController {

	private final OrderService orderService;

	// constructor injection of the OrderService
	public OrderController(OrderService orderService) {
		this.orderService = orderService;
	}

	// converting the order item DTOs into order item models
	private List<OrderItem> convertToOrderItems(List<OrderItemRequest> requests) {
		List<OrderItem> items = new ArrayList<>();
		for (OrderItemRequest request : requests) {
			OrderItem item = new OrderItem();
			item.setProductId(request.productId());
			item.setQuantity(request.quantity());
			items.add(item);
		}
		return items;
	}

	// retrieving all orders
	@GetMapping
	public Flux<Order> getAllOrders() {
		return orderService.getAllOrders();
	}

	// retrieving an order by its ID
	@GetMapping("/{id}")
	public Mono<Order> getOrderById(@PathVariable String id) {
		return orderService.getOrderById(id);
	}

	// retrieving all orders belonging to a specific customer
	@GetMapping("/customer/{customerId}")
	public Flux<Order> getOrdersByCustomerId(@PathVariable String customerId) {
		return orderService.getOrdersByCustomerId(customerId);
	}

	// creating a new order
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Mono<Order> createOrder(@Valid @RequestBody OrderCreateRequest request) {
		Order order = new Order();
		order.setCustomerId(request.customerId());
		order.setItems(convertToOrderItems(request.items()));
		return orderService.createOrder(order);
	}

	// updating an existing order
	@PutMapping("/{id}")
	public Mono<Order> updateOrder(@PathVariable String id, @Valid @RequestBody OrderUpdateRequest request) {
		Order order = new Order();
		order.setItems(convertToOrderItems(request.items()));
		return orderService.updateOrder(id, order);
	}

	// updating the status of an existing order
	@PatchMapping("/{id}/status")
	public Mono<Order> updateOrderStatus(@PathVariable String id, @RequestBody OrderStatusRequest request) {
		if (request.status() == null) {
			return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Order status is required"));
		}
		return orderService.updateOrderStatus(id, request.status());
	}

	// cancelling an existing order
	@PatchMapping("/{id}/cancel")
	public Mono<Order> cancelOrder(@PathVariable String id) {
		return orderService.cancelOrder(id);
	}

	// deleting an existing order
	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public Mono<Void> deleteOrder(@PathVariable String id) {
		return orderService.deleteOrder(id);
	}

	// request object used when updating an order's status
	public record OrderStatusRequest(Order.Status status) {
	}
}

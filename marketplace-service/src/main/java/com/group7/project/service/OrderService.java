
package com.group7.project.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.group7.project.model.Customer;
import com.group7.project.model.Order;
import com.group7.project.model.OrderItem;
import com.group7.project.model.Product;
import com.group7.project.repository.CustomerRepository;
import com.group7.project.repository.OrderRepository;
import com.group7.project.repository.ProductRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

//Group 7 Project - COMP303_001
//NAME: Haris Maleji
//STUDENT ID: 301480078
//Group Members: Haris Maleji, Sienna Halladeen, Parineet Kaur, Daniel Pagulong
//DATE: 2026-12-11

//this service class handles the business logic related to orders
@Service
public class OrderService {

	private final OrderRepository orderRepository;
	private final ProductRepository productRepository;
	private final CustomerRepository customerRepository;

	// Constructor injection of the three repositories
	public OrderService(OrderRepository orderRepository, ProductRepository productRepository,
			CustomerRepository customerRepository) {
		this.orderRepository = orderRepository;
		this.productRepository = productRepository;
		this.customerRepository = customerRepository;
	}

	// this method will retrieve all orders from the database
	public Flux<Order> getAllOrders() {
		return orderRepository.findAll();
	}

	// this method will retrieve an order by its ID
	public Mono<Order> getOrderById(String id) {
		return orderRepository.findById(id)
				.switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found")));
	}

	// this method will retrieve all orders by the customer's ID
	public Flux<Order> getOrdersByCustomerId(String customerId) {
		return orderRepository.findByCustomerId(customerId);
	}

	// this method validates that the customer exists
	private Mono<Customer> validateCustomer(String customerId) {
		if (customerId == null || customerId.isBlank()) {
			return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Customer ID is required"));
		}
		return customerRepository.findById(customerId).switchIfEmpty(
				Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Customer does not exist")));
	}

	// validating the customer and products before creating an order
	private Mono<Void> validateOrder(Order order) {
		// checking whether the order contains any items
		if (order.getItems() == null || order.getItems().isEmpty()) {
			return Mono.error(
					new ResponseStatusException(HttpStatus.BAD_REQUEST, "Order must contain at least one product"));
		}
		// checking for invalid quantities and duplicate products
		Set<String> productIds = new HashSet<>();
		for (OrderItem item : order.getItems()) {
			if (item == null || item.getProductId() == null || item.getProductId().isBlank()
					|| item.getQuantity() == null || item.getQuantity() <= 0) {
				return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid product or quantity"));
			}
			// checking whether the product already exists in the order
			if (!productIds.add(item.getProductId())) {
				return Mono.error(
						new ResponseStatusException(HttpStatus.BAD_REQUEST, "Duplicate products are not allowed"));
			}
		}

		// validating the customer
		return validateCustomer(order.getCustomerId()).thenMany(Flux.fromIterable(order.getItems()))
				// validating each product
				.concatMap(item -> productRepository.findById(item.getProductId())
						.switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST,
								"Product does not exist: " + item.getProductId())))
						.flatMap(product -> {
							// checking whether the product is discontinued
							if (product.getStatus() == Product.Status.DISCONTINUED) {
								return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST,
										"Product is discontinued: " + product.getName()));
							}
							// checking whether enough stock is available
							if (product.getStock() < item.getQuantity()) {
								return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST,
										"Insufficient stock for product: " + product.getName()));
							}
							return Mono.empty();
						}))
				.then();
	}

	// this method will calculate the subtotal for each order item
	private Mono<OrderItem> calculateOrderItem(OrderItem item) {
		return productRepository.findById(item.getProductId())
				.switchIfEmpty(
						Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product does not exist")))
				.map(product -> {
					// retrieving the current price from the database
					item.setUnitPrice(product.getPrice());
					// calculating the subtotal using price multiplied by quantity
					item.setSubtotal(product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
					return item;
				});
	}

	// this method will calculate the prices for all items in the order
	private Mono<List<OrderItem>> calculateOrderItems(Order order) {

		return Flux.fromIterable(order.getItems()).concatMap(this::calculateOrderItem).collectList();
	}

	// this method will calculate the total amount of the order
	private BigDecimal calculateTotalAmount(List<OrderItem> items) {
		return items.stream().map(OrderItem::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
	}

	// this method will deduct the stock for each product in the order
	private Mono<Void> deductStock(List<OrderItem> items) {
		return Flux.fromIterable(items)
				.concatMap(item -> productRepository.findById(item.getProductId())
						.switchIfEmpty(Mono
								.error(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product does not exist")))
						.flatMap(product -> {
							// checking whether the product is discontinued
							if (product.getStatus() == Product.Status.DISCONTINUED) {
								return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST,
										"Product is discontinued: " + product.getName()));
							}
							// checking whether enough stock is available
							if (product.getStock() < item.getQuantity()) {
								return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST,
										"Insufficient stock for product: " + product.getName()));
							}
							// deducting the stock
							product.setStock(product.getStock() - item.getQuantity());
							// updating the product status
							if (product.getStock() == 0) {
								product.setStatus(Product.Status.OUT_OF_STOCK);
							} else {
								product.setStatus(Product.Status.AVAILABLE);
							}
							return productRepository.save(product);
						}))
				.then();
	}

	// this method will create a new order in the database
	@Transactional
	public Mono<Order> createOrder(Order order) {
		return validateOrder(order).then(Mono.defer(() -> validateCustomer(order.getCustomerId())))
				.flatMap(customer -> {
					// setting the initial order details
					order.setId(null);
					order.setOrderDate(LocalDate.now());
					order.setStatus(Order.Status.PLACED);
					order.setShippingAddress(customer.getAddress());
					return calculateOrderItems(order);
				}).flatMap(items -> {
					// calculating the total amount
					BigDecimal totalAmount = calculateTotalAmount(items);
					order.setItems(items);
					order.setTotalAmount(totalAmount);
					// deducting the stock before saving the order
					return deductStock(items).then(Mono.defer(() -> orderRepository.save(order)));
				});
	}

	// this method checks whether an order status transition is valid
	private boolean isValidStatusTransition(Order.Status currentStatus, Order.Status newStatus) {

		return switch (currentStatus) {

		case PLACED -> newStatus == Order.Status.PROCESSING;

		case PROCESSING -> newStatus == Order.Status.SHIPPED;

		case SHIPPED -> newStatus == Order.Status.DELIVERED;

		case DELIVERED, CANCELLED -> false;
		};
	}

	// this method will create an order status update in the database
	@Transactional
	public Mono<Order> updateOrderStatus(String orderId, Order.Status newStatus) {
		return getOrderById(orderId).flatMap(order -> {
			if (!isValidStatusTransition(order.getStatus(), newStatus)) {
				return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST,
						"Invalid status transition from " + order.getStatus() + " to " + newStatus));
			}
			order.setStatus(newStatus);
			return orderRepository.save(order);
		});
	}

	// this method will restore the stock for each product in the order when an
	// order is cancelled
	private Mono<Void> restoreStock(List<OrderItem> items) {
		return Flux.fromIterable(items)
				.concatMap(item -> productRepository.findById(item.getProductId())
						.switchIfEmpty(Mono
								.error(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product does not exist")))
						.flatMap(product -> {
							// restoring the stock
							product.setStock(product.getStock() + item.getQuantity());
							// updating the product status
							if (product.getStatus() == Product.Status.OUT_OF_STOCK) {
								product.setStatus(Product.Status.AVAILABLE);
							}
							return productRepository.save(product);
						}))
				.then();
	}

	// this method will cancel an existing order in the database
	@Transactional
	public Mono<Order> cancelOrder(String orderId) {
		return getOrderById(orderId).flatMap(order -> {
			if (order.getStatus() == Order.Status.CANCELLED) {
				return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Order is already cancelled"));
			}
			if (order.getStatus() != Order.Status.PLACED && order.getStatus() != Order.Status.PROCESSING) {
				return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST,
						"Only placed or processing orders can be cancelled"));
			}
			return restoreStock(order.getItems()).then(Mono.defer(() -> {
				order.setStatus(Order.Status.CANCELLED);
				return orderRepository.save(order);
			}));
		});
	}

	// this method will update an existing order in the database
	@Transactional
	public Mono<Order> updateOrder(String orderId, Order updatedOrder) {
		return getOrderById(orderId).flatMap(existingOrder -> {
			if (existingOrder.getStatus() != Order.Status.PLACED) {
				return Mono.error(
						new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only placed orders can be updated"));
			}
			// preventing the customer from being changed
			updatedOrder.setCustomerId(existingOrder.getCustomerId());
			// restoring the original inventory first
			return restoreStock(existingOrder.getItems())
					// validating the updated order
					.then(Mono.defer(() -> validateOrder(updatedOrder)))
					// calculating the updated prices
					.then(Mono.defer(() -> calculateOrderItems(updatedOrder))).flatMap(items -> {
						// updating the existing order details
						existingOrder.setItems(items);
						existingOrder.setTotalAmount(calculateTotalAmount(items));
						// deducting the updated quantities
						return deductStock(items).then(Mono.defer(() -> orderRepository.save(existingOrder)));
					});
		});
	}

	// this method will safely delete an order from the database
	@Transactional
	public Mono<Void> deleteOrder(String orderId) {
		return getOrderById(orderId).flatMap(existingOrder -> {
			// cancelled orders have already had their stock restored
			if (existingOrder.getStatus() == Order.Status.CANCELLED) {
				return orderRepository.delete(existingOrder);
			}
			// restoring inventory only for placed orders
			if (existingOrder.getStatus() == Order.Status.PLACED) {
				return restoreStock(existingOrder.getItems())
						.then(Mono.defer(() -> orderRepository.delete(existingOrder)));
			}
			return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Only placed or cancelled orders can be deleted"));
		});
	}
}

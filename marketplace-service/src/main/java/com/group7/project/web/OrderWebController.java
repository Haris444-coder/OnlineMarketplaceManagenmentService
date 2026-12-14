//Group 7 Project - COMP303_001
//NAME: Parineet Kaur
//STUDENT ID: <your number>
//Group Members: Haris Maleji, Sienna Halladeen, Parineet Kaur, Daniel Pagulong
//DATE: 2026-12-13

package com.group7.project.web;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import com.group7.project.model.Customer;
import com.group7.project.model.Order;
import com.group7.project.model.OrderItem;
import com.group7.project.model.Product;
import com.group7.project.service.CustomerService;
import com.group7.project.service.OrderService;
import com.group7.project.service.ProductService;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

// Thymeleaf pages for placing orders, order history, status updates and cancellation
@Controller
@RequestMapping("/orders")
public class OrderWebController {

	// number of product rows shown on the order form
	private static final int ITEM_ROWS = 5;

	private final OrderService orderService;
	private final CustomerService customerService;
	private final ProductService productService;

	public OrderWebController(OrderService orderService, CustomerService customerService,
			ProductService productService) {
		this.orderService = orderService;
		this.customerService = customerService;
		this.productService = productService;
	}

	// Order history: all orders, or one customer's orders
	@GetMapping
	public String list(@RequestParam(required = false) String customerId, Model model) {
		Flux<Order> orders = (customerId == null || customerId.isBlank())
				? orderService.getAllOrders()
				: orderService.getOrdersByCustomerId(customerId);
		model.addAttribute("orders", orders);
		model.addAttribute("customerId", customerId);
		model.addAttribute("customers", customerService.getAllCustomers());
		addNameMaps(model);
		return "orders/list";
	}

	// Order details
	@GetMapping("/{id}")
	public String details(@PathVariable String id, Model model) {
		addDetailsData(id, model);
		return "orders/details";
	}

	// Empty order form with blank product rows
	@GetMapping("/new")
	public String newForm(Model model) {
		Order order = new Order();
		padItems(order);
		model.addAttribute("order", order);
		addFormData(model);
		return "orders/form";
	}

	// Place the order - the service validates stock, calculates the total
	// and deducts inventory
	@PostMapping("/save")
	public Mono<String> save(@ModelAttribute Order order, Model model) {
		// keep only the rows where a product was chosen
		List<OrderItem> chosen = new ArrayList<>();
		for (OrderItem item : order.getItems()) {
			if (item != null && item.getProductId() != null && !item.getProductId().isBlank()) {
				chosen.add(item);
			}
		}
		order.setItems(chosen);

		return orderService.createOrder(order)
				.map(saved -> "redirect:/orders/" + saved.getId())
				.onErrorResume(e -> {
					padItems(order);
					model.addAttribute("order", order);
					addFormData(model);
					model.addAttribute("error", messageOf(e));
					return Mono.just("orders/form");
				});
	}

	// Change status - the service blocks invalid transitions
	@PostMapping("/{id}/status")
	public Mono<String> updateStatus(@PathVariable String id, @RequestParam Order.Status status, Model model) {
		return orderService.updateOrderStatus(id, status)
				.thenReturn("redirect:/orders/" + id)
				.onErrorResume(e -> showDetailsWithError(id, e, model));
	}

	// Cancel - the service restores the product stock
	@PostMapping("/{id}/cancel")
	public Mono<String> cancel(@PathVariable String id, Model model) {
		return orderService.cancelOrder(id)
				.thenReturn("redirect:/orders/" + id)
				.onErrorResume(e -> showDetailsWithError(id, e, model));
	}

	// Delete (ADMIN only)
	@PostMapping("/{id}/delete")
	public Mono<String> delete(@PathVariable String id, Model model) {
		return orderService.deleteOrder(id)
				.thenReturn("redirect:/orders")
				.onErrorResume(e -> showDetailsWithError(id, e, model));
	}

	// ----- helpers -----

	// shows the details page again with an error message
	private Mono<String> showDetailsWithError(String id, Throwable e, Model model) {
		addDetailsData(id, model);
		model.addAttribute("error", messageOf(e));
		return Mono.just("orders/details");
	}

	private void addDetailsData(String id, Model model) {
		model.addAttribute("order", orderService.getOrderById(id));
		model.addAttribute("statuses", Order.Status.values());
		addNameMaps(model);
	}

	// id -> name maps so pages show names instead of ids
	private void addNameMaps(Model model) {
		model.addAttribute("customerNames",
				customerService.getAllCustomers().collectMap(Customer::getId, Customer::getName));
		model.addAttribute("productNames",
				productService.getAllProducts().collectMap(Product::getId, Product::getName));
	}

	// customers + only products that can be ordered
	private void addFormData(Model model) {
		model.addAttribute("customers", customerService.getAllCustomers());
		model.addAttribute("products", productService.getAllProducts()
				.filter(p -> p.getStatus() == Product.Status.AVAILABLE));
	}

	// makes sure the form always has ITEM_ROWS rows
	private void padItems(Order order) {
		List<OrderItem> items = new ArrayList<>(order.getItems());
		while (items.size() < ITEM_ROWS) {
			items.add(new OrderItem());
		}
		order.setItems(items);
	}

	// turns an exception into a readable message for the page
	private String messageOf(Throwable e) {
		if (e instanceof ResponseStatusException rse && rse.getReason() != null) {
			return rse.getReason();
		}
		return "Something went wrong: " + e.getMessage();
	}
}

// (your header comment)
package com.group7.project.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.group7.project.model.Customer;
import com.group7.project.service.CustomerService;

import reactor.core.publisher.Mono;

// Thymeleaf pages for customer profiles (ADMIN only, enforced in SecurityConfig)
@Controller
@RequestMapping("/customers")
public class CustomerWebController {

    private final CustomerService customerService;

    public CustomerWebController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("customers", customerService.getAllCustomers());
        return "customers/list";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable String id, Model model) {
        model.addAttribute("customer", customerService.getCustomerById(id));
        return "customers/details";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("customer", new Customer());
        return "customers/form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable String id, Model model) {
        model.addAttribute("customer", customerService.getCustomerById(id));
        return "customers/form";
    }

    // Register a new customer, or update an existing one
    @PostMapping("/save")
    public Mono<String> save(@ModelAttribute Customer customer, Model model) {
        Mono<Customer> result = (customer.getId() == null || customer.getId().isBlank())
                ? customerService.createCustomer(customer)
                : customerService.updateCustomer(customer.getId(), customer);

        return result.thenReturn("redirect:/customers")
                .onErrorResume(e -> {
                    model.addAttribute("customer", customer);
                    model.addAttribute("error", messageOf(e));
                    return Mono.just("customers/form");
                });
    }

    @PostMapping("/{id}/delete")
    public Mono<String> delete(@PathVariable String id, Model model) {
        return customerService.deleteCustomer(id)
                .thenReturn("redirect:/customers")
                .onErrorResume(e -> {
                    model.addAttribute("customers", customerService.getAllCustomers());
                    model.addAttribute("error", messageOf(e));
                    return Mono.just("customers/list");
                });
    }

    private String messageOf(Throwable e) {
        if (e instanceof ResponseStatusException rse && rse.getReason() != null) {
            return rse.getReason();
        }
        return "Something went wrong: " + e.getMessage();
    }
}
// (your header comment)
package com.group7.project.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.group7.project.model.Product;
import com.group7.project.model.Seller;
import com.group7.project.service.ProductService;
import com.group7.project.service.SellerService;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

// Thymeleaf pages for product management, search and filtering
@Controller
@RequestMapping("/products")
public class ProductWebController {

    // Categories offered in the dropdowns
    private static final String[] CATEGORIES = {"Electronics", "Clothing", "Books", "Home", "Other"};

    private final ProductService productService;
    private final SellerService sellerService;

    public ProductWebController(ProductService productService, SellerService sellerService) {
        this.productService = productService;
        this.sellerService = sellerService;
    }

    // List products, with optional search by name OR filter by category
    @GetMapping
    public String list(@RequestParam(required = false) String name,
                       @RequestParam(required = false) String category,
                       Model model) {
        Flux<Product> products;
        if (name != null && !name.isBlank()) {
            products = productService.getProductsByName(name);
        } else if (category != null && !category.isBlank()) {
            products = productService.getProductsByCategory(category);
        } else {
            products = productService.getAllProducts();
        }
        model.addAttribute("products", products);
        model.addAttribute("name", name);
        model.addAttribute("category", category);
        addCommon(model);
        return "products/list";
    }

    // Products filtered by a chosen seller
    @GetMapping("/by-seller")
    public String bySeller(@RequestParam(required = false) String sellerId, Model model) {
        model.addAttribute("sellers", sellerService.getAllSellers());
        model.addAttribute("sellerId", sellerId);
        model.addAttribute("products", (sellerId == null || sellerId.isBlank())
                ? Flux.empty() : productService.getProductsBySeller(sellerId));
        addCommon(model);
        return "products/by-seller";
    }

    // Product details
    @GetMapping("/{id}")
    public String details(@PathVariable String id, Model model) {
        model.addAttribute("product", productService.getProductById(id));
        addCommon(model);
        return "products/details";
    }

    // Empty form
    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("product", new Product());
        addFormData(model);
        return "products/form";
    }

    // Pre-filled form
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable String id, Model model) {
        model.addAttribute("product", productService.getProductById(id));
        addFormData(model);
        return "products/form";
    }

    // Create or update; the service checks the seller exists and sets stock status
    @PostMapping("/save")
    public Mono<String> save(@ModelAttribute Product product, Model model) {
        Mono<Product> result = (product.getId() == null || product.getId().isBlank())
                ? productService.createProduct(product)
                : productService.updateProduct(product.getId(), product);

        return result.thenReturn("redirect:/products")
                .onErrorResume(e -> {
                    model.addAttribute("product", product);
                    addFormData(model);
                    model.addAttribute("error", messageOf(e));
                    return Mono.just("products/form");
                });
    }

    // Delete - the service refuses if an order uses this product
    @PostMapping("/{id}/delete")
    public Mono<String> delete(@PathVariable String id, Model model) {
        return productService.deleteProduct(id)
                .thenReturn("redirect:/products")
                .onErrorResume(e -> {
                    model.addAttribute("products", productService.getAllProducts());
                    addCommon(model);
                    model.addAttribute("error", messageOf(e));
                    return Mono.just("products/list");
                });
    }

    // Data every product page needs: categories + seller id -> name map
    private void addCommon(Model model) {
        model.addAttribute("categories", CATEGORIES);
        model.addAttribute("sellerNames",
                sellerService.getAllSellers().collectMap(Seller::getId, Seller::getName));
    }

    // Extra data for the add/edit form
    private void addFormData(Model model) {
        addCommon(model);
        model.addAttribute("sellers", sellerService.getAllSellers());
        model.addAttribute("statuses", Product.Status.values());
    }

    private String messageOf(Throwable e) {
        if (e instanceof ResponseStatusException rse && rse.getReason() != null) {
            return rse.getReason();
        }
        return "Something went wrong: " + e.getMessage();
    }
}
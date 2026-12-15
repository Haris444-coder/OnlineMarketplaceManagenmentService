// (your header comment)
package com.group7.project.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.group7.project.model.Seller;
import com.group7.project.service.SellerService;

import reactor.core.publisher.Mono;

// Thymeleaf pages for seller management (ADMIN only, enforced in SecurityConfig)
@Controller
@RequestMapping("/sellers")
public class SellerWebController {

    private final SellerService sellerService;

    public SellerWebController(SellerService sellerService) {
        this.sellerService = sellerService;
    }

    // List all sellers - a Flux is resolved by Thymeleaf before rendering
    @GetMapping
    public String list(Model model) {
        model.addAttribute("sellers", sellerService.getAllSellers());
        return "sellers/list";
    }

    // Show one seller's details
    @GetMapping("/{id}")
    public String details(@PathVariable String id, Model model) {
        model.addAttribute("seller", sellerService.getSellerById(id));
        return "sellers/details";
    }

    // Empty form for a new seller
    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("seller", new Seller());
        model.addAttribute("statuses", Seller.Status.values());
        return "sellers/form";
    }

    // Form pre-filled with an existing seller
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable String id, Model model) {
        model.addAttribute("seller", sellerService.getSellerById(id));
        model.addAttribute("statuses", Seller.Status.values());
        return "sellers/form";
    }

    // Save: creates if no id, updates if id exists
    @PostMapping("/save")
    public Mono<String> save(@ModelAttribute Seller seller, Model model) {
        Mono<Seller> result = (seller.getId() == null || seller.getId().isBlank())
                ? sellerService.createSeller(seller)
                : sellerService.updateSeller(seller.getId(), seller);

        return result.thenReturn("redirect:/sellers")
                .onErrorResume(e -> {
                    // show the form again with the error message
                    model.addAttribute("seller", seller);
                    model.addAttribute("statuses", Seller.Status.values());
                    model.addAttribute("error", messageOf(e));
                    return Mono.just("sellers/form");
                });
    }

    // Delete - the service refuses if the seller still has products
    @PostMapping("/{id}/delete")
    public Mono<String> delete(@PathVariable String id, Model model) {
        return sellerService.deleteSeller(id)
                .thenReturn("redirect:/sellers")
                .onErrorResume(e -> {
                    model.addAttribute("sellers", sellerService.getAllSellers());
                    model.addAttribute("error", messageOf(e));
                    return Mono.just("sellers/list");
                });
    }

    // Turns an exception into a readable message for the page
    private String messageOf(Throwable e) {
        if (e instanceof ResponseStatusException rse && rse.getReason() != null) {
            return rse.getReason();
        }
        return "Something went wrong: " + e.getMessage();
    }
}
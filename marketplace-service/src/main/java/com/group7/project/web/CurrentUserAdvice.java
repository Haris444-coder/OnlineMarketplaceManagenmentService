// (your header comment here)
package com.group7.project.web;

import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

// Runs before every Thymeleaf page and adds the logged-in user's
// name and role flags to the model, because sec:authorize role checks
// are not supported in reactive WebFlux apps.
@ControllerAdvice
public class CurrentUserAdvice {

    @ModelAttribute
    public Mono<Void> addUserInfo(ServerWebExchange exchange, Model model) {
        return exchange.getPrincipal()
                .cast(Authentication.class)
                .doOnNext(auth -> {
                    // collect the user's roles, e.g. ROLE_ADMIN
                    Set<String> roles = auth.getAuthorities().stream()
                            .map(GrantedAuthority::getAuthority)
                            .collect(Collectors.toSet());

                    model.addAttribute("username", auth.getName());
                    model.addAttribute("isAdmin", roles.contains("ROLE_ADMIN"));
                    model.addAttribute("isSeller", roles.contains("ROLE_SELLER"));
                    model.addAttribute("isCustomer", roles.contains("ROLE_CUSTOMER"));
                })
                .then();
    }
}
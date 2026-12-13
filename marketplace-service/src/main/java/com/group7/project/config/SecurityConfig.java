//Group 7 Project - COMP303_001
//NAME: Parineet Kaur
//STUDENT ID: <your number>
//Group Members: Haris Maleji, Sienna Halladeen, Parineet Kaur, Daniel Pagulong
//DATE: 2026-12-13

package com.group7.project.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.userdetails.MapReactiveUserDetailsService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.config.Customizer;
import org.springframework.security.core.userdetails.User;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {
	@Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public MapReactiveUserDetailsService users(PasswordEncoder encoder) {
        UserDetails admin = User.withUsername("admin")
                .password(encoder.encode("admin123")).roles("ADMIN").build();
        UserDetails seller = User.withUsername("seller")
                .password(encoder.encode("seller123")).roles("SELLER").build();
        UserDetails customer = User.withUsername("customer")
                .password(encoder.encode("customer123")).roles("CUSTOMER").build();
        return new MapReactiveUserDetailsService(admin, seller, customer);
    }

    @Bean
    public SecurityWebFilterChain filterChain(ServerHttpSecurity http) {
        return http
            .csrf(csrf -> csrf.disable())
            .authorizeExchange(ex -> ex
                .pathMatchers("/login", "/css/**", "/js/**", "/images/**").permitAll()
                // ----- REST APIs (used by the gateway, React and Postman) -----
                // any logged-in user can read products and sellers
                .pathMatchers(HttpMethod.GET, "/api/products/**", "/api/sellers/**").authenticated()
                // only ADMIN and SELLER can create, update or delete products
                .pathMatchers("/api/products/**").hasAnyRole("ADMIN", "SELLER")
                // only ADMIN can manage sellers
                .pathMatchers("/api/sellers/**").hasRole("ADMIN")
                // only ADMIN can change order status, edit or delete orders
                .pathMatchers(HttpMethod.PATCH, "/api/orders/*/status").hasRole("ADMIN")
                .pathMatchers(HttpMethod.PUT, "/api/orders/**").hasRole("ADMIN")
                .pathMatchers(HttpMethod.DELETE, "/api/orders/**").hasRole("ADMIN")
                // ADMIN and CUSTOMER can view, place and cancel orders
                .pathMatchers("/api/orders/**").hasAnyRole("ADMIN", "CUSTOMER")
                // ADMIN and CUSTOMER can read customers, only ADMIN can change them
                .pathMatchers(HttpMethod.GET, "/api/customers/**").hasAnyRole("ADMIN", "CUSTOMER")
                .pathMatchers("/api/customers/**").hasRole("ADMIN")
                // ----- Thymeleaf pages -----
                .pathMatchers("/sellers/**", "/customers/**").hasRole("ADMIN")
                // only ADMIN and SELLER can change products
                .pathMatchers("/products/new", "/products/save",
                              "/products/*/edit", "/products/*/delete").hasAnyRole("ADMIN", "SELLER")
                // only ADMIN can change order status or delete orders
                .pathMatchers("/orders/*/status", "/orders/*/delete").hasRole("ADMIN")
                // ADMIN and CUSTOMER can place, view and cancel orders
                .pathMatchers("/orders", "/orders/**").hasAnyRole("ADMIN", "CUSTOMER")
                // everyone logged in can browse products
                .anyExchange().authenticated())
            .formLogin(form -> form.loginPage("/login"))
            .httpBasic(Customizer.withDefaults())
            .logout(Customizer.withDefaults())
            .build();
    }

}

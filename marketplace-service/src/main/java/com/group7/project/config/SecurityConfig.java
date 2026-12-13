//Group 7 Project - COMP303_001
//NAME: Parineet Kaur
//STUDENT ID: <your number>
//Group Members: Haris Maleji, Sienna Halladeen, Parineet Kaur, Daniel Pagulong
//DATE: 2026-12-13

package com.group7.project.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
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
                .pathMatchers("/login", "/css/**").permitAll()
                .pathMatchers("/sellers/**", "/customers/**").hasRole("ADMIN")
                // only ADMIN and SELLER can change products
                .pathMatchers("/products/new", "/products/save",
                              "/products/*/edit", "/products/*/delete").hasAnyRole("ADMIN", "SELLER")
                // everyone logged in can browse products
                .anyExchange().authenticated())
            .formLogin(Customizer.withDefaults())
            .httpBasic(Customizer.withDefaults())
            .logout(Customizer.withDefaults())
            .build();
    }

}

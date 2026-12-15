//Group 7 Project - COMP303_001
//NAME: Parineet Kaur
//STUDENT ID: <your number>
//Group Members: Haris Maleji, Sienna Halladeen, Parineet Kaur, Daniel Pagulong
//DATE: 2026-12-13

package com.group7.project.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// @Controller (not @RestController) returns a Thymeleaf view name, not JSON
@Controller
public class HomeController {

    // Home page shown after login
    @GetMapping("/")
    public String home() {
        return "home";   // -> templates/home.html
    }

    // Custom login page. Spring Security itself handles the POST /login,
    // checks the password and redirects to /login?error or /login?logout.
    @GetMapping("/login")
    public String login() {
        return "login";  // -> templates/login.html
    }
}

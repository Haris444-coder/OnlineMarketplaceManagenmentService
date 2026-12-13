// (your header comment here)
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
}
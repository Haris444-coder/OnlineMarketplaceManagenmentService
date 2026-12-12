package com.group7.project;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Group7Comp303001ProjectApplication {

	public static void main(String[] args) {
		SpringApplication.run(Group7Comp303001ProjectApplication.class, args);
		System.out.print("Group 7 Project - COMP303_001\n"
				+ "Group Members: Haris Maleji, Sienna Halladeen, Parineet Kaur, Daniel Pagulong\nDATE: 2026-12-11");
		System.out.println("\nMarketplace Service is running on port 8081 'http://localhost:8081'");
	}

}

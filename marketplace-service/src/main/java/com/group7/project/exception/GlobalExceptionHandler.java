package com.group7.project.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebInputException;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

//Group 7 Project - COMP303_001
//NAME: Haris Maleji
//STUDENT ID: 301480078
//Group Members: Haris Maleji, Sienna Halladeen, Parineet Kaur, Daniel Pagulong
//DATE: 2026-12-12

//this class handles exceptions across all REST controllers
@RestControllerAdvice
public class GlobalExceptionHandler {

	// handling business logic exceptions
	@ExceptionHandler(ResponseStatusException.class)
	public ResponseEntity<Map<String, Object>> handleResponseStatusException(ResponseStatusException ex) {

		Map<String, Object> response = new LinkedHashMap<>();

		HttpStatus status = HttpStatus.resolve(ex.getStatusCode().value());

		response.put("timestamp", Instant.now().toString());
		response.put("status", ex.getStatusCode().value());
		response.put("error", status == null ? "Request failed" : status.getReasonPhrase());
		response.put("message", ex.getReason());

		return ResponseEntity.status(ex.getStatusCode()).body(response);
	}

	// handling DTO validation errors
	@ExceptionHandler(WebExchangeBindException.class)
	public ResponseEntity<Map<String, Object>> handleValidationException(WebExchangeBindException ex) {

		Map<String, String> errors = new LinkedHashMap<>();

		ex.getFieldErrors().forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));

		Map<String, Object> response = new LinkedHashMap<>();

		response.put("timestamp", Instant.now().toString());
		response.put("status", 400);
		response.put("error", "Bad Request");
		response.put("message", "Request validation failed");
		response.put("errors", errors);

		return ResponseEntity.badRequest().body(response);
	}

	// handling invalid JSON and incorrect data types
	@ExceptionHandler(ServerWebInputException.class)
	public ResponseEntity<Map<String, Object>> handleInvalidInput(ServerWebInputException ex) {

		Map<String, Object> response = new LinkedHashMap<>();

		response.put("timestamp", Instant.now().toString());
		response.put("status", 400);
		response.put("error", "Bad Request");
		response.put("message", "Invalid request data or JSON format");

		return ResponseEntity.badRequest().body(response);
	}
}

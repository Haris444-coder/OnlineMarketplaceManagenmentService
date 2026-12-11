
package com.gateway.group7;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;

import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/customers")
public class CustomersController {

    private final WebClientService webClientService;

    public CustomersController(WebClientService webClientService) {
        this.webClientService = webClientService;
    }

    // GET - List all customers
    @GetMapping
    public Mono<ResponseEntity<String>> getAllCustomers() {

        return forwardGet("/api/customers");
    }

    // GET - Retrieve customer by ID
    @GetMapping("/{id}")
    public Mono<ResponseEntity<String>> getCustomerById(
            @PathVariable String id) {

        return forwardGet("/api/customers/" + id);
    }

    // POST - Register a new customer
    @PostMapping
    public Mono<ResponseEntity<String>> createCustomer(
            @RequestBody String customerData) {

        return forwardPost(customerData);
    }

    // PUT - Update customer
    @PutMapping("/{id}")
    public Mono<ResponseEntity<String>> updateCustomer(
            @PathVariable String id,
            @RequestBody String customerData) {

        return forwardPut("/api/customers/" + id, customerData);
    }

    // DELETE - Delete customer
    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<String>> deleteCustomer(
            @PathVariable String id) {

        return forwardDelete("/api/customers/" + id);
    }

    // Reusable GET forwarding method
    private Mono<ResponseEntity<String>> forwardGet(String path) {

        return executeRequest(() ->
            webClientService.getWebClient("MICROSERVICE_1")
                .get()
                .uri(path)
                .exchangeToMono(response ->
                    response.toEntity(String.class)
                )
        );
    }

    // Reusable POST forwarding method
    private Mono<ResponseEntity<String>> forwardPost(
            String data) {

        return executeRequest(() ->
            webClientService.getWebClient("MICROSERVICE_1")
                .post()
                .uri("/api/customers")
                .bodyValue(data)
                .exchangeToMono(response ->
                    response.toEntity(String.class)
                )
        );
    }

    // Reusable PUT forwarding method
    private Mono<ResponseEntity<String>> forwardPut(
            String path, String data) {

        return executeRequest(() ->
            webClientService.getWebClient("MICROSERVICE_1")
                .put()
                .uri(path)
                .bodyValue(data)
                .exchangeToMono(response ->
                    response.toEntity(String.class)
                )
        );
    }

    // Reusable DELETE forwarding method
    private Mono<ResponseEntity<String>> forwardDelete(
            String path) {

        return executeRequest(() ->
            webClientService.getWebClient("MICROSERVICE_1")
                .delete()
                .uri(path)
                .exchangeToMono(response ->
                    response.toEntity(String.class)
                )
        );
    }

    // Common error handling
    private Mono<ResponseEntity<String>> executeRequest(
            java.util.function.Supplier<Mono<ResponseEntity<String>>> request) {

        try {
            return request.get()
                .onErrorResume(error ->
                    Mono.just(
                        ResponseEntity.status(503)
                            .body("Microservice 1 is unavailable")
                    )
                );

        } catch (Exception error) {
            return Mono.just(
                ResponseEntity.status(503)
                    .body("Microservice 1 is unavailable")
            );
        }
    }
}

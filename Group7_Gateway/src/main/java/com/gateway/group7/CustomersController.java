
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
    public Mono<ResponseEntity<String>> getAllCustomers(
            @RequestHeader("Authorization") String authorization) {

        return forwardGet("/api/customers", authorization);
    }

    // GET - Retrieve customer by ID
    @GetMapping("/{id}")
    public Mono<ResponseEntity<String>> getCustomerById(
            @PathVariable String id,
            @RequestHeader("Authorization") String authorization) {

        return forwardGet("/api/customers/" + id, authorization);
    }

    // POST - Register a new customer
    @PostMapping
    public Mono<ResponseEntity<String>> createCustomer(
            @RequestBody String customerData,
            @RequestHeader("Authorization") String authorization) {

        return forwardPost(customerData, authorization);
    }

    // PUT - Update customer
    @PutMapping("/{id}")
    public Mono<ResponseEntity<String>> updateCustomer(
            @PathVariable String id,
            @RequestBody String customerData,
            @RequestHeader("Authorization") String authorization) {

        return forwardPut("/api/customers/" + id, customerData, authorization);
    }

    // DELETE - Delete customer
    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<String>> deleteCustomer(
            @PathVariable String id,
            @RequestHeader("Authorization") String authorization) {

        return forwardDelete("/api/customers/" + id, authorization);
    }

    // Reusable GET forwarding method
    private Mono<ResponseEntity<String>> forwardGet(
            String path, String authorization) {

        return executeRequest(() ->
            webClientService.getWebClient("marketplace-service")
                .get()
                .uri(path)
                .header("Authorization", authorization)
                .exchangeToMono(response ->
                    response.toEntity(String.class)
                )
        );
    }

    // Reusable POST forwarding method
    private Mono<ResponseEntity<String>> forwardPost(
            String data, String authorization) {

        return executeRequest(() ->
            webClientService.getWebClient("marketplace-service")
                .post()
                .uri("/api/customers")
                .header("Authorization", authorization)
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON).bodyValue(data)
                .exchangeToMono(response ->
                    response.toEntity(String.class)
                )
        );
    }

    // Reusable PUT forwarding method
    private Mono<ResponseEntity<String>> forwardPut(
            String path, String data, String authorization) {

        return executeRequest(() ->
            webClientService.getWebClient("marketplace-service")
                .put()
                .uri(path)
                .header("Authorization", authorization)
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON).bodyValue(data)
                .exchangeToMono(response ->
                    response.toEntity(String.class)
                )
        );
    }

    // Reusable DELETE forwarding method
    private Mono<ResponseEntity<String>> forwardDelete(
            String path, String authorization) {

        return executeRequest(() ->
            webClientService.getWebClient("marketplace-service")
                .delete()
                .uri(path)
                .header("Authorization", authorization)
                .exchangeToMono(response ->
                    response.toEntity(String.class)
                )
        );
    }

    // Error handling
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


package com.gateway.group7;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;

import reactor.core.publisher.Mono;

import java.util.function.Supplier;

@RestController
@RequestMapping("/api/orders")
public class OrdersController {

    private final WebClientService webClientService;

    public OrdersController(WebClientService webClientService) {
        this.webClientService = webClientService;
    }

    // GET - List all orders
    @GetMapping
    public Mono<ResponseEntity<String>> getAllOrders() {
        return forwardGet("/api/orders");
    }

    // GET - Retrieve order by ID
    @GetMapping("/{id}")
    public Mono<ResponseEntity<String>> getOrderById(
            @PathVariable String id) {

        return forwardGet("/api/orders/" + id);
    }

    // POST - Create a new order
    @PostMapping
    public Mono<ResponseEntity<String>> createOrder(
            @RequestBody String orderData) {

        return forwardPost("/api/orders", orderData);
    }

    // PUT - Update an existing order
    @PutMapping("/{id}")
    public Mono<ResponseEntity<String>> updateOrder(
            @PathVariable String id,
            @RequestBody String orderData) {

        return forwardPut("/api/orders/" + id, orderData);
    }

    // DELETE - Delete an order
    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<String>> deleteOrder(
            @PathVariable String id) {

        return forwardDelete("/api/orders/" + id);
    }

    // GET - Retrieve a customer's order history
    @GetMapping("/customer/{customerId}")
    public Mono<ResponseEntity<String>> getCustomerOrderHistory(
            @PathVariable String customerId) {

        return forwardGet(
            "/api/orders/customer/" + customerId
        );
    }

    // PATCH - Update order status
    @PatchMapping("/{id}/status")
    public Mono<ResponseEntity<String>> updateOrderStatus(
            @PathVariable String id,
            @RequestBody String statusData) {

        return forwardPatch(
            "/api/orders/" + id + "/status",
            statusData
        );
    }

    // POST - Cancel an order
    @PostMapping("/{id}/cancel")
    public Mono<ResponseEntity<String>> cancelOrder(
            @PathVariable String id) {

        return forwardPost(
            "/api/orders/" + id + "/cancel",
            "{}"
        );
    }

    // Reusable GET method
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

    // Reusable POST method
    private Mono<ResponseEntity<String>> forwardPost(
            String path, String data) {

        return executeRequest(() ->
            webClientService.getWebClient("MICROSERVICE_1")
                .post()
                .uri(path)
                .bodyValue(data)
                .exchangeToMono(response ->
                    response.toEntity(String.class)
                )
        );
    }

    // Reusable PUT method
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

    // Reusable PATCH method
    private Mono<ResponseEntity<String>> forwardPatch(
            String path, String data) {

        return executeRequest(() ->
            webClientService.getWebClient("MICROSERVICE_1")
                .patch()
                .uri(path)
                .bodyValue(data)
                .exchangeToMono(response ->
                    response.toEntity(String.class)
                )
        );
    }

    // Reusable DELETE method
    private Mono<ResponseEntity<String>> forwardDelete(String path) {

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
            Supplier<Mono<ResponseEntity<String>>> request) {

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

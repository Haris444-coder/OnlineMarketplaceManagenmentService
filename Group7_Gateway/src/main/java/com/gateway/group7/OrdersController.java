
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
    public Mono<ResponseEntity<String>> getAllOrders(
            @RequestHeader("Authorization") String authorization) {

        return forwardGet("/api/orders", authorization);
    }

    // GET - Retrieve order by ID
    @GetMapping("/{id}")
    public Mono<ResponseEntity<String>> getOrderById(
            @PathVariable String id,
            @RequestHeader("Authorization") String authorization) {

        return forwardGet("/api/orders/" + id, authorization);
    }

    // POST - Create a new order
    @PostMapping
    public Mono<ResponseEntity<String>> createOrder(
            @RequestBody String orderData,
            @RequestHeader("Authorization") String authorization) {

        return forwardPost("/api/orders", orderData, authorization);
    }

    // PUT - Update an existing order
    @PutMapping("/{id}")
    public Mono<ResponseEntity<String>> updateOrder(
            @PathVariable String id,
            @RequestBody String orderData,
            @RequestHeader("Authorization") String authorization) {

        return forwardPut("/api/orders/" + id, orderData, authorization);
    }

    // DELETE - Delete an order
    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<String>> deleteOrder(
            @PathVariable String id,
            @RequestHeader("Authorization") String authorization) {

        return forwardDelete("/api/orders/" + id, authorization);
    }

    // GET - Retrieve a customer's order history
    @GetMapping("/customer/{customerId}")
    public Mono<ResponseEntity<String>> getCustomerOrderHistory(
            @PathVariable String customerId,
            @RequestHeader("Authorization") String authorization) {

        return forwardGet(
            "/api/orders/customer/" + customerId,
            authorization
        );
    }

    // PATCH - Update order status
    @PatchMapping("/{id}/status")
    public Mono<ResponseEntity<String>> updateOrderStatus(
            @PathVariable String id,
            @RequestBody String statusData,
            @RequestHeader("Authorization") String authorization) {

        return forwardPatch(
            "/api/orders/" + id + "/status",
            statusData,
            authorization
        );
    }

    // PATCH - Cancel an order
    @PatchMapping("/{id}/cancel")
    public Mono<ResponseEntity<String>> cancelOrder(
            @PathVariable String id,
            @RequestHeader("Authorization") String authorization) {

        return forwardPatch(
            "/api/orders/" + id + "/cancel",
            "{}",
            authorization
        );
    }

    // Reusable GET method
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

    // Reusable POST method
    private Mono<ResponseEntity<String>> forwardPost(
            String path, String data, String authorization) {

        return executeRequest(() ->
            webClientService.getWebClient("marketplace-service")
                .post()
                .uri(path)
                .header("Authorization", authorization)
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON).bodyValue(data)
                .exchangeToMono(response ->
                    response.toEntity(String.class)
                )
        );
    }

    // Reusable PUT method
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

    // Reusable PATCH method
    private Mono<ResponseEntity<String>> forwardPatch(
            String path, String data, String authorization) {

        return executeRequest(() ->
            webClientService.getWebClient("marketplace-service")
                .patch()
                .uri(path)
                .header("Authorization", authorization)
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON).bodyValue(data)
                .exchangeToMono(response ->
                    response.toEntity(String.class)
                )
        );
    }

    // Reusable DELETE method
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

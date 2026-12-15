
package com.gateway.group7;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.reactive.function.client.WebClient;

import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/products")
public class ProductsController {

    private final WebClientService webClientService;

    public ProductsController(WebClientService webClientService) {
        this.webClientService = webClientService;
    }

    @GetMapping
    public Mono<ResponseEntity<String>> getAllProducts(
            @RequestHeader("Authorization") String authorization) {

        try {
            WebClient webClient =
                    webClientService.getWebClient("marketplace-service");

            return webClient.get()
                    .uri("/api/products")
                    .header("Authorization", authorization)
                    .exchangeToMono(response -> response.toEntity(String.class))
                    .onErrorResume(error ->
                            Mono.just(ResponseEntity.status(503)
                                    .body("Microservice 1 is unavailable")));

        } catch (Exception error) {
            return Mono.just(ResponseEntity.status(503)
                    .body("Microservice 1 is unavailable"));
        }
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<String>> getProductById(
            @PathVariable String id,
            @RequestHeader("Authorization") String authorization) {

        try {
            WebClient webClient =
                    webClientService.getWebClient("marketplace-service");

            return webClient.get()
                    .uri("/api/products/" + id)
                    .header("Authorization", authorization)
                    .exchangeToMono(response -> response.toEntity(String.class))
                    .onErrorResume(error ->
                            Mono.just(ResponseEntity.status(503)
                                    .body("Microservice 1 is unavailable")));

        } catch (Exception error) {
            return Mono.just(ResponseEntity.status(503)
                    .body("Microservice 1 is unavailable"));
        }
    }

    @GetMapping("/search")
    public Mono<ResponseEntity<String>> searchProducts(
            @RequestParam String name,
            @RequestHeader("Authorization") String authorization) {

        try {
            WebClient webClient =
                    webClientService.getWebClient("marketplace-service");

            return webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/products/search")
                            .queryParam("name", name)
                            .build())
                    .header("Authorization", authorization)
                    .exchangeToMono(response -> response.toEntity(String.class))
                    .onErrorResume(error ->
                            Mono.just(ResponseEntity.status(503)
                                    .body("Microservice 1 is unavailable")));

        } catch (Exception error) {
            return Mono.just(ResponseEntity.status(503)
                    .body("Microservice 1 is unavailable"));
        }
    }

    @GetMapping("/category/{category}")
    public Mono<ResponseEntity<String>> getProductsByCategory(
            @PathVariable String category,
            @RequestHeader("Authorization") String authorization) {

        try {
            WebClient webClient =
                    webClientService.getWebClient("marketplace-service");

            return webClient.get()
                    .uri("/api/products/category/" + category)
                    .header("Authorization", authorization)
                    .exchangeToMono(response -> response.toEntity(String.class))
                    .onErrorResume(error ->
                            Mono.just(ResponseEntity.status(503)
                                    .body("Microservice 1 is unavailable")));

        } catch (Exception error) {
            return Mono.just(ResponseEntity.status(503)
                    .body("Microservice 1 is unavailable"));
        }
    }

    @GetMapping("/seller/{sellerId}")
    public Mono<ResponseEntity<String>> getProductsBySeller(
            @PathVariable String sellerId,
            @RequestHeader("Authorization") String authorization) {

        try {
            WebClient webClient =
                    webClientService.getWebClient("marketplace-service");

            return webClient.get()
                    .uri("/api/products/seller/" + sellerId)
                    .header("Authorization", authorization)
                    .exchangeToMono(response -> response.toEntity(String.class))
                    .onErrorResume(error ->
                            Mono.just(ResponseEntity.status(503)
                                    .body("Microservice 1 is unavailable")));

        } catch (Exception error) {
            return Mono.just(ResponseEntity.status(503)
                    .body("Microservice 1 is unavailable"));
        }
    }

    @PostMapping
    public Mono<ResponseEntity<String>> createProduct(
            @RequestBody String productData,
            @RequestHeader("Authorization") String authorization) {

        try {
            WebClient webClient =
                    webClientService.getWebClient("marketplace-service");

            return webClient.post()
                    .uri("/api/products")
                    .header("Authorization", authorization)
                    .contentType(org.springframework.http.MediaType.APPLICATION_JSON).bodyValue(productData)
                    .exchangeToMono(response -> response.toEntity(String.class))
                    .onErrorResume(error ->
                            Mono.just(ResponseEntity.status(503)
                                    .body("Microservice 1 is unavailable")));

        } catch (Exception error) {
            return Mono.just(ResponseEntity.status(503)
                    .body("Microservice 1 is unavailable"));
        }
    }

    @PutMapping("/{id}")
    public Mono<ResponseEntity<String>> updateProduct(
            @PathVariable String id,
            @RequestBody String productData,
            @RequestHeader("Authorization") String authorization) {

        try {
            WebClient webClient =
                    webClientService.getWebClient("marketplace-service");

            return webClient.put()
                    .uri("/api/products/" + id)
                    .header("Authorization", authorization)
                    .contentType(org.springframework.http.MediaType.APPLICATION_JSON).bodyValue(productData)
                    .exchangeToMono(response -> response.toEntity(String.class))
                    .onErrorResume(error ->
                            Mono.just(ResponseEntity.status(503)
                                    .body("Microservice 1 is unavailable")));

        } catch (Exception error) {
            return Mono.just(ResponseEntity.status(503)
                    .body("Microservice 1 is unavailable"));
        }
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<String>> deleteProduct(
            @PathVariable String id,
            @RequestHeader("Authorization") String authorization) {

        try {
            WebClient webClient =
                    webClientService.getWebClient("marketplace-service");

            return webClient.delete()
                    .uri("/api/products/" + id)
                    .header("Authorization", authorization)
                    .exchangeToMono(response -> response.toEntity(String.class))
                    .onErrorResume(error ->
                            Mono.just(ResponseEntity.status(503)
                                    .body("Microservice 1 is unavailable")));

        } catch (Exception error) {
            return Mono.just(ResponseEntity.status(503)
                    .body("Microservice 1 is unavailable"));
        }
    }
}

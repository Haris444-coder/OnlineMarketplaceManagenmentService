
package com.gateway.group7;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;

import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/sellers")
public class SellersController {

    private final WebClientService webClientService;

    public SellersController(WebClientService webClientService) {
        this.webClientService = webClientService;
    }

    @GetMapping
    public Mono<ResponseEntity<String>> getAllSellers(
            @RequestHeader("Authorization") String authorization) {

        try {
            WebClient webClient = webClientService.getWebClient("marketplace-service");

            return webClient.get()
                    .uri("/api/sellers")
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
    public Mono<ResponseEntity<String>> getSellerById(
            @PathVariable String id,
            @RequestHeader("Authorization") String authorization) {

        try {
            WebClient webClient = webClientService.getWebClient("marketplace-service");

            return webClient.get()
                    .uri("/api/sellers/" + id)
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
    public Mono<ResponseEntity<String>> createSeller(
            @RequestBody String sellerData,
            @RequestHeader("Authorization") String authorization) {

        try {
            WebClient webClient = webClientService.getWebClient("marketplace-service");

            return webClient.post()
                    .uri("/api/sellers")
                    .header("Authorization", authorization)
                    .contentType(org.springframework.http.MediaType.APPLICATION_JSON).bodyValue(sellerData)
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
    public Mono<ResponseEntity<String>> updateSeller(
            @PathVariable String id,
            @RequestBody String sellerData,
            @RequestHeader("Authorization") String authorization) {

        try {
            WebClient webClient = webClientService.getWebClient("marketplace-service");

            return webClient.put()
                    .uri("/api/sellers/" + id)
                    .header("Authorization", authorization)
                    .contentType(org.springframework.http.MediaType.APPLICATION_JSON).bodyValue(sellerData)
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
    public Mono<ResponseEntity<String>> deleteSeller(
            @PathVariable String id,
            @RequestHeader("Authorization") String authorization) {

        try {
            WebClient webClient = webClientService.getWebClient("marketplace-service");

            return webClient.delete()
                    .uri("/api/sellers/" + id)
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

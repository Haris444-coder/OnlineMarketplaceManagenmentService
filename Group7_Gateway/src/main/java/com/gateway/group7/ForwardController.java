
package com.gateway.group7;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/forward")
public class ForwardController {

    private final WebClientService webClientService;

    public ForwardController(WebClientService webClientService) {
        this.webClientService = webClientService;
    }

    @GetMapping("/test")
    public Mono<String> testForward(
            @RequestHeader("Authorization") String authorization) {

        try {
            WebClient webClient =
                    webClientService.getWebClient("marketplace-service");

            return webClient.get()
                    .uri("/api/test")
                    .header("Authorization", authorization)
                    .retrieve()
                    .bodyToMono(String.class)
                    .onErrorResume(error ->
                            Mono.just("Gateway error: " + error.getMessage()));

        } catch (Exception error) {
            return Mono.just("Gateway error: " + error.getMessage());
        }
    }

    @RequestMapping(
        value = "/{serviceName}/**",
        method = {
            RequestMethod.GET,
            RequestMethod.POST,
            RequestMethod.PUT,
            RequestMethod.PATCH,
            RequestMethod.DELETE
        }
    )
    public Mono<ResponseEntity<String>> forwardRequest(
            @PathVariable String serviceName,
            ServerWebExchange exchange) {

        try {
            WebClient webClient =
                    webClientService.getWebClient(serviceName);

            ServerHttpRequest request = exchange.getRequest();

            String fullPath =
                    request.getPath().pathWithinApplication().value();

            String prefix = "/api/forward/" + serviceName;
            String targetPath = fullPath.substring(prefix.length());

            String query = request.getURI().getRawQuery();

            if (query != null) {
                targetPath += "?" + query;
            }

            HttpHeaders headers = new HttpHeaders();
            headers.addAll(request.getHeaders());

            headers.remove(HttpHeaders.HOST);
            headers.remove(HttpHeaders.CONTENT_LENGTH);
            headers.remove(HttpHeaders.TRANSFER_ENCODING);

            return webClient
                    .method(request.getMethod())
                    .uri(targetPath)
                    .headers(h -> h.addAll(headers))
                    .body(BodyInserters.fromDataBuffers(
                            request.getBody()))
                    .exchangeToMono(response ->
                        response.bodyToMono(String.class)
                            .defaultIfEmpty("")
                            .map(body -> ResponseEntity
                                    .status(response.statusCode())
                                    .body(body))
                    );

        } catch (Exception error) {
            return Mono.just(
                    ResponseEntity.internalServerError()
                        .body("Gateway error: " + error.getMessage())
            );
        }
    }
}

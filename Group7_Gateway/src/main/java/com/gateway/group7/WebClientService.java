package com.gateway.group7;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class WebClientService {

    private final WebClient.Builder webClientBuilder;
    private final DiscoveryService discoveryService;

    public WebClientService(
            WebClient.Builder webClientBuilder,
            DiscoveryService discoveryService) {

        this.webClientBuilder = webClientBuilder;
        this.discoveryService = discoveryService;
    }

    public WebClient getWebClient(String serviceName) {

        String serviceUrl =
                discoveryService.getServiceUrl(serviceName);

        return webClientBuilder
                .baseUrl(serviceUrl)
                .build();
    }
}
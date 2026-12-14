package com.gateway.group7;

import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DiscoveryService {

    private final DiscoveryClient discoveryClient;

    public DiscoveryService(DiscoveryClient discoveryClient) {
        this.discoveryClient = discoveryClient;
    }

    public String getServiceUrl(String serviceName) {

        List<ServiceInstance> instances =
                discoveryClient.getInstances(serviceName);

        if (instances == null || instances.isEmpty()) {
            throw new RuntimeException(
                    "Service is unavailable: " + serviceName);
        }

        ServiceInstance instance = instances.get(0);

        return instance.getUri().toString();
    }
}
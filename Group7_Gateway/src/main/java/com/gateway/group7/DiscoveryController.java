package com.gateway.group7;

import com.gateway.group7.DiscoveryService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/discovery")
public class DiscoveryController {

    private final DiscoveryService discoveryService;

    public DiscoveryController(DiscoveryService discoveryService) {
        this.discoveryService = discoveryService;
    }

    @GetMapping("/{serviceName}")
    public String discoverService(@PathVariable String serviceName) {
        return discoveryService.getServiceUrl(serviceName);
    }
}
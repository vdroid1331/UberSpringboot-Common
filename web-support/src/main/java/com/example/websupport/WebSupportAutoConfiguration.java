package com.example.websupport;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
public class WebSupportAutoConfiguration {

    @Bean
    ApiErrors apiErrors() {
        return new ApiErrors();
    }

    @Bean
    ServiceClients serviceClients(LoadBalancerClient loadBalancer, ServiceTokenSource tokens) {
        return new ServiceClients(loadBalancer, tokens);
    }
}

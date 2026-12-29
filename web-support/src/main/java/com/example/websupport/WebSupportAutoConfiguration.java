package com.example.websupport;

import com.example.contracts.ServiceNames;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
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

    @Bean(initMethod = "start", destroyMethod = "stop")
    @ConditionalOnProperty("flags.enabled")
    Flags flags(ServiceClients clients) {
        return new Flags(clients.create(Flags.Api.class, ServiceNames.ADMIN));
    }
}

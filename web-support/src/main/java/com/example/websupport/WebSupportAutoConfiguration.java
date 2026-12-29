package com.example.websupport;

import com.example.contracts.ServiceNames;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;

@AutoConfiguration
public class WebSupportAutoConfiguration {

    /**
     * What people read, in their language: the texts of all services, and those in {@code errors_<language>.properties} of this one.
     * The key is the English text, so without a translation the English one is shown.
     */
    @Bean
    @ConditionalOnMissingBean(name = "messageSource")
    MessageSource messageSource() {
        ReloadableResourceBundleMessageSource messages = new ReloadableResourceBundleMessageSource();
        messages.setBasenames("classpath:errors", "classpath:common-errors");
        messages.setDefaultEncoding("UTF-8");
        messages.setFallbackToSystemLocale(false);
        return messages;
    }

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

package com.example.websupport;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.cloud.client.loadbalancer.LoadBalancerInterceptor;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.PutExchange;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.net.ConnectException;
import java.net.http.HttpClient;
import java.net.http.HttpConnectTimeoutException;
import java.time.Duration;

/**
 * Builds clients for other services from interfaces with {@code @GetExchange}-style methods.
 * The address is looked up in Eureka on every call, so services can start and restart in any order.
 *
 * <p>4xx answers are thrown as {@link HttpClientErrorException}, because the caller has to handle them.
 * Any other failure becomes {@link ServiceUnavailableException}.
 */
public class ServiceClients {

    private static final int ATTEMPTS = 3;
    private static final Duration PAUSE = Duration.ofMillis(200);

    private final LoadBalancerClient loadBalancer;
    private final ServiceTokenSource tokens;
    private final HttpClient httpClient = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(2))
            .build();

    public ServiceClients(LoadBalancerClient loadBalancer, ServiceTokenSource tokens) {
        this.loadBalancer = loadBalancer;
        this.tokens = tokens;
    }

    public <T> T create(Class<T> api, String service) {
        if (!Modifier.isPublic(api.getModifiers())) {
            throw new IllegalArgumentException(api.getName() + " has to be public");
        }
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(5));
        RestClient restClient = RestClient.builder()
                .baseUrl("http://" + service)
                .requestFactory(requestFactory)
                .requestInterceptor((request, body, execution) -> {
                    request.getHeaders().setBearerAuth(tokens.token());
                    return execution.execute(request, body);
                })
                .requestInterceptor(new LoadBalancerInterceptor(loadBalancer))
                .build();
        T client = HttpServiceProxyFactory.builderFor(RestClientAdapter.create(restClient)).build().createClient(api);
        return protect(api, client, service);
    }

    /** Adds retries and a circuit breaker. */
    static <T> T protect(Class<T> api, T client, String service) {
        CircuitBreaker breaker = CircuitBreaker.of(service, CircuitBreakerConfig.custom()
                .slidingWindowSize(10)
                .minimumNumberOfCalls(5)
                .waitDurationInOpenState(Duration.ofSeconds(10))
                .permittedNumberOfCallsInHalfOpenState(2)
                .ignoreExceptions(HttpClientErrorException.class)
                .build());
        return api.cast(Proxy.newProxyInstance(api.getClassLoader(), new Class<?>[]{api}, (proxy, method, args) -> {
            if (method.getDeclaringClass() == Object.class) {
                return invoke(client, method, args);
            }
            try {
                return breaker.executeCallable(() -> callWithRetry(client, method, args));
            } catch (HttpClientErrorException ex) {
                throw ex;
            } catch (Exception ex) { // includes an open circuit breaker
                throw new ServiceUnavailableException(service, ex);
            }
        }));
    }

    private static Object callWithRetry(Object client, Method method, Object[] args) throws Exception {
        for (int attempt = 1; ; attempt++) {
            try {
                return invoke(client, method, args);
            } catch (HttpClientErrorException ex) {
                throw ex;
            } catch (Exception ex) {
                if (attempt == ATTEMPTS || !safeToRepeat(method, ex)) {
                    throw ex;
                }
                Thread.sleep(PAUSE.multipliedBy(attempt));
            }
        }
    }

    /** GET and PUT can always be repeated. POST only if the request never reached the other service. */
    private static boolean safeToRepeat(Method method, Exception ex) {
        if (method.isAnnotationPresent(GetExchange.class) || method.isAnnotationPresent(PutExchange.class)) {
            return true;
        }
        for (Throwable cause = ex; cause != null; cause = cause.getCause()) {
            if (cause instanceof ConnectException || cause instanceof HttpConnectTimeoutException) {
                return true;
            }
        }
        return false;
    }

    private static Object invoke(Object target, Method method, Object[] args) throws Exception {
        try {
            return method.invoke(target, args);
        } catch (InvocationTargetException ex) {
            if (ex.getCause() instanceof Exception cause) {
                throw cause;
            }
            throw ex;
        }
    }
}

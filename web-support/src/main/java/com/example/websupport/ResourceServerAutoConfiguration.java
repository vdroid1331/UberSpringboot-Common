package com.example.websupport;

import jakarta.servlet.DispatcherType;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureOrder;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Every service checks the token itself and refuses anything it was not told to allow.
 * Roles become {@code ROLE_X}, permissions keep their name (for example {@code ride:view}).
 */
@AutoConfiguration
@AutoConfigureOrder(Ordered.HIGHEST_PRECEDENCE)
@EnableWebSecurity
@EnableMethodSecurity
public class ResourceServerAutoConfiguration {

    public static final String ISSUER = "uber-auth";
    /** The authority of someone who entered a second factor in the last ten minutes. */
    public static final String SECOND_FACTOR = "SECOND_FACTOR";
    /** The claim with the time they did, in seconds. */
    public static final String SECOND_FACTOR_AT = "second_factor_at";

    private static final Duration SECOND_FACTOR_LIFE = Duration.ofMinutes(10);

    @Bean
    SecurityFilterChain apiSecurity(HttpSecurity http, ObjectProvider<PublicPaths> publicPaths) throws Exception {
        SecurityErrors errors = new SecurityErrors();
        String[] open = publicPaths.stream().flatMap(paths -> List.of(paths.patterns()).stream()).toArray(String[]::new);
        return http
                // Safe without CSRF tokens: services only accept a bearer header, never a cookie. The gateway checks CSRF.
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> {
                    auth.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll();
                    auth.requestMatchers("/actuator/health", "/v3/api-docs/**", "/swagger-ui.html", "/swagger-ui/**").permitAll();
                    if (open.length > 0) {
                        auth.requestMatchers(open).permitAll();
                    }
                    auth.anyRequest().authenticated();
                })
                .oauth2ResourceServer(server -> server
                        .authenticationEntryPoint(errors)
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(converter())))
                .exceptionHandling(handling -> handling.authenticationEntryPoint(errors).accessDeniedHandler(errors))
                .build();
    }

    @Bean
    @ConditionalOnMissingBean
    JwtDecoder jwtDecoder(@Value("${auth.url:http://localhost:7475}") String authUrl) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(authUrl + "/.well-known/jwks.json").build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(ISSUER));
        return decoder;
    }

    @Bean
    @ConditionalOnMissingBean
    ServiceTokenSource serviceTokenSource(@Value("${auth.url:http://localhost:7475}") String authUrl,
                                          @Value("${spring.application.name}") String name,
                                          @Value("${SERVICE_SECRET}") String secret) {
        return new RemoteServiceTokens(authUrl, name, secret);
    }

    public static JwtAuthenticationConverter converter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(ResourceServerAutoConfiguration::authorities);
        return converter;
    }

    private static Collection<GrantedAuthority> authorities(Jwt jwt) {
        List<GrantedAuthority> result = new ArrayList<>();
        claim(jwt, "roles").forEach(role -> result.add(new SimpleGrantedAuthority("ROLE_" + role)));
        claim(jwt, "permissions").forEach(permission -> result.add(new SimpleGrantedAuthority(permission)));
        if (jwt.getClaim(SECOND_FACTOR_AT) instanceof Number at && Instant.ofEpochSecond(at.longValue()).plus(SECOND_FACTOR_LIFE).isAfter(Instant.now())) {
            result.add(new SimpleGrantedAuthority(SECOND_FACTOR));
        }
        return result;
    }

    private static List<String> claim(Jwt jwt, String name) {
        List<String> values = jwt.getClaimAsStringList(name);
        return values == null ? List.of() : values;
    }
}

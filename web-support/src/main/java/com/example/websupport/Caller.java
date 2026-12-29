package com.example.websupport;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

/** Who is calling, taken from the token. Services never accept a user ID for this from the path or body. */
public record Caller(Authentication authentication) {

    public static Caller of(Authentication authentication) {
        return new Caller(authentication);
    }

    /** Only for users. A service has no ID. */
    public Long id() {
        return Long.valueOf(authentication.getName());
    }

    public boolean is(Long userId) {
        return userId != null && userId.toString().equals(authentication.getName());
    }

    /** For refunds, role changes and exports: a stolen, still open session is not enough for them. */
    public void requireSecondFactor() {
        if (!has(ResourceServerAutoConfiguration.SECOND_FACTOR)) {
            throw new SecondFactorNeededException();
        }
    }

    /** A role such as {@code ROLE_SERVICE} or a permission such as {@code ride:view}. */
    public boolean has(String authority) {
        return authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority).anyMatch(authority::equals);
    }
}

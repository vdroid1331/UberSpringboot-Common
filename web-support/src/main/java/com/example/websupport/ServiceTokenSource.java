package com.example.websupport;

/** Supplies the token this service uses to call other services. */
@FunctionalInterface
public interface ServiceTokenSource {

    String token();
}

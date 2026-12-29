package com.example.contracts;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/** @param via places in between, in order. Can be empty */
public record RouteRequest(@NotNull @Valid GeoPoint from, @NotNull @Valid GeoPoint to, @Size(max = 10) List<@NotNull @Valid GeoPoint> via) {

    public RouteRequest {
        via = via == null ? List.of() : via;
    }

    public RouteRequest(GeoPoint from, GeoPoint to) {
        this(from, to, List.of());
    }
}

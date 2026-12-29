package com.example.websupport;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * The part of a table's request that is the same everywhere. All of it can be left out.
 *
 * @param sort the name of a column, with {@code -} in front for descending
 */
public record TableRequest(@Min(0) @Max(100_000) Integer page, @Min(1) @Max(100) Integer size, String sort) {

    public TableRequest {
        page = page == null ? 0 : page;
        size = size == null ? 20 : size;
        sort = sort == null ? "" : sort;
    }
}

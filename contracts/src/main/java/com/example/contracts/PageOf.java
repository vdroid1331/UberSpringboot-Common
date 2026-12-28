package com.example.contracts;

import java.util.List;

/** One page of a list. {@code more} says whether there is another one. */
public record PageOf<T>(List<T> items, int page, boolean more) {
}

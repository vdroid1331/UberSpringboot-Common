package com.example.contracts;

/**
 * A driver who could take a ride.
 *
 * @param etaSeconds how long the way to the pickup takes
 * @param queuePlace the place in the queue of an airport, from 1. Empty anywhere else
 */
public record Candidate(Long driverId, long etaSeconds, Integer queuePlace) {
}

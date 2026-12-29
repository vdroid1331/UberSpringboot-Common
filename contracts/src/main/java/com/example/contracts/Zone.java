package com.example.contracts;

import java.util.List;

/** An area on the map with its own rules. */
public record Zone(Long id, String name, Type type, List<GeoPoint> area) {

    public enum Type {
        /** Where a city has these, rides start only inside of them. */
        SERVICE_AREA,
        NO_PICKUP,
        /** Drivers wait in a queue, and a pickup can cost a fee. */
        AIRPORT
    }

    /** Counts how often a line to the east crosses the border: an odd number means inside. */
    public boolean contains(GeoPoint point) {
        boolean inside = false;
        for (int i = 0, j = area.size() - 1; i < area.size(); j = i++) {
            GeoPoint a = area.get(i);
            GeoPoint b = area.get(j);
            if (a.latitude() > point.latitude() != b.latitude() > point.latitude()
                    && point.longitude() < (b.longitude() - a.longitude()) * (point.latitude() - a.latitude()) / (b.latitude() - a.latitude()) + a.longitude()) {
                inside = !inside;
            }
        }
        return inside;
    }
}

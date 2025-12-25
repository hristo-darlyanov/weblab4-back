package hristo.bg.model;

import java.time.Instant;

public record ResultRow(
        double x,
        double y,
        double r,
        boolean hit,
        long executionTimeMs,
        Instant timestamp
) {}

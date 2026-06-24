package com.architharness.inventoryreservation.common;

import java.time.Instant;
import java.util.Map;

public record ApiError(
        String message,
        Map<String, String> fieldErrors,
        Instant timestamp,
        String path
) {
    public static ApiError of(String message, String path) {
        return new ApiError(message, Map.of(), Instant.now(), path);
    }

    public static ApiError withFieldErrors(String message, Map<String, String> fieldErrors, String path) {
        return new ApiError(message, fieldErrors, Instant.now(), path);
    }
}

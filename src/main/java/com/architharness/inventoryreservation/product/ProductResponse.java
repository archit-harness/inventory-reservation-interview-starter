package com.architharness.inventoryreservation.product;

import java.time.Instant;

public record ProductResponse(
        Long id,
        String sku,
        String name,
        String description,
        int onHandQuantity,
        Instant createdAt,
        Instant updatedAt
) {
    static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getSku(),
                product.getName(),
                product.getDescription(),
                product.getOnHandQuantity(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}

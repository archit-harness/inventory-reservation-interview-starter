package com.architharness.inventoryreservation.product;

public record AvailabilityResponse(
        Long productId,
        String sku,
        int onHandQuantity,
        int availableQuantity
) {
    static AvailabilityResponse from(Product product) {
        return new AvailabilityResponse(
                product.getId(),
                product.getSku(),
                product.getOnHandQuantity(),
                product.getOnHandQuantity()
        );
    }
}

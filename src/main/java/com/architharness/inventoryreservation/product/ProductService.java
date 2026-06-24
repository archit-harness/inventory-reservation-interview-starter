package com.architharness.inventoryreservation.product;

import com.architharness.inventoryreservation.common.ConflictException;
import com.architharness.inventoryreservation.common.ResourceNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        ensureSkuIsAvailable(request.sku(), null);
        Product product = Product.from(request);
        return ProductResponse.from(productRepository.save(product));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> list() {
        return productRepository.findAll().stream()
                .map(ProductResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse get(Long id) {
        return ProductResponse.from(findProduct(id));
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = findProduct(id);
        ensureSkuIsAvailable(request.sku(), id);
        product.updateFrom(request);
        return ProductResponse.from(product);
    }

    @Transactional
    public void delete(Long id) {
        Product product = findProduct(id);
        productRepository.delete(product);
    }

    @Transactional(readOnly = true)
    public AvailabilityResponse getAvailability(Long id) {
        return AvailabilityResponse.from(findProduct(id));
    }

    private Product findProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product %d was not found".formatted(id)));
    }

    private void ensureSkuIsAvailable(String sku, Long currentProductId) {
        String normalizedSku = sku.trim();
        productRepository.findBySku(normalizedSku)
                .filter(existing -> !existing.getId().equals(currentProductId))
                .ifPresent(existing -> {
                    throw new ConflictException("Product sku '%s' already exists".formatted(normalizedSku));
                });
    }
}

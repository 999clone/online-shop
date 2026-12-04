package org.example.service;

import org.example.model.entity.Product;
import org.example.model.exception.BusinessRuleException;
import org.example.model.exception.ValidationException;

import java.util.List;

/**
 * Service managing warehouse inventory operations for administrators (User Stories 28 and 29).
 */
public class InventoryService {
    private final ProductService productService;

    public InventoryService(ProductService productService) {
        this.productService = productService;
    }

    /**
     * User Story 28: View product inventory (Admin only).
     */
    public List<Product> getInventoryList() {
        return productService.getAllProductsForAdmin();
    }

    /**
     * User Story 29: Change inventory (increase or decrease).
     * Prevents stock from becoming less than 0.
     */
    public Product adjustStock(String productId, int delta) {
        Product product = productService.getProductById(productId);
        if (delta == 0) {
            throw new ValidationException("مقدار تغییر موجودی نمی‌تواند صفر باشد.");
        }

        if (delta > 0) {
            product.increaseStock(delta);
        } else {
            int decreaseAmount = Math.abs(delta);
            if (product.getStock() < decreaseAmount) {
                throw new BusinessRuleException("کاهش موجودی امکان‌پذیر نیست؛ موجودی فعلی (" +
                        product.getStock() + ") کمتر از مقدار درخواستی (" + decreaseAmount + ") است و موجودی منفی نمی‌شود.");
            }
            product.decreaseStock(decreaseAmount);
        }

        return product;
    }

    /**
     * User Story 29: Direct stock set.
     */
    public Product setStock(String productId, int newStock) {
        if (newStock < 0) {
            throw new ValidationException("موجودی کالا نباید عدد منفی باشد.");
        }
        Product product = productService.getProductById(productId);
        product.setStock(newStock);
        return product;
    }
}

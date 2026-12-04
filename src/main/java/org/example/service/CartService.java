package org.example.service;

import org.example.model.entity.Cart;
import org.example.model.entity.Product;
import org.example.model.exception.BusinessRuleException;
import org.example.model.exception.ValidationException;

/**
 * Service managing customer shopping cart operations (User Stories 15 to 19).
 */
public class CartService {
    private final InMemoryDataStore dataStore;
    private final ProductService productService;

    public CartService(InMemoryDataStore dataStore, ProductService productService) {
        this.dataStore = dataStore;
        this.productService = productService;
    }

    /**
     * User Story 16: Retrieve cart for authenticated user. Total price is system-computed.
     */
    public Cart getOrCreateCart(String userId) {
        if (userId == null || userId.isBlank()) {
            throw new ValidationException("شناسه کاربر برای دسترسی به سبد خرید الزامی است.");
        }
        return dataStore.getCarts().computeIfAbsent(userId, Cart::new);
    }

    /**
     * User Story 15: Add product to cart.
     */
    public void addToCart(String userId, String productId, int quantity) {
        Cart cart = getOrCreateCart(userId);
        Product product = productService.getProductById(productId);
        cart.addItem(product, quantity);
    }

    /**
     * User Story 17: Update quantity of a product in the cart.
     */
    public void updateItemQuantity(String userId, String productId, int newQuantity) {
        Cart cart = getOrCreateCart(userId);
        Product product = productService.getProductById(productId);
        cart.updateQuantity(productId, newQuantity, product.getStock());
    }

    /**
     * User Story 18: Remove a product from the cart.
     */
    public void removeFromCart(String userId, String productId) {
        Cart cart = getOrCreateCart(userId);
        cart.removeItem(productId);
    }

    /**
     * User Story 19: Clear all items from the cart. Count and total become zero.
     */
    public void clearCart(String userId) {
        Cart cart = getOrCreateCart(userId);
        cart.clear();
    }
}

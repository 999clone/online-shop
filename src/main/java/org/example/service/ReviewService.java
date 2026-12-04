package org.example.service;

import org.example.model.entity.Order;
import org.example.model.entity.Review;
import org.example.model.entity.User;
import org.example.model.enums.OrderStatus;
import org.example.model.exception.BusinessRuleException;
import org.example.model.exception.NotFoundException;
import org.example.model.exception.ValidationException;
import org.example.model.value.OrderItem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Service managing reviews and ratings (User Stories 30, 31, 32).
 */
public class ReviewService {
    private final InMemoryDataStore dataStore;
    private final ProductService productService;
    private final UserService userService;

    public ReviewService(InMemoryDataStore dataStore, ProductService productService, UserService userService) {
        this.dataStore = dataStore;
        this.productService = productService;
        this.userService = userService;
    }

    /**
     * Checks whether a customer has purchased a product in a finalized (PAID, PROCESSING, SHIPPED, DELIVERED) order.
     */
    public boolean hasCustomerPurchasedProduct(String userId, String productId) {
        for (Order order : dataStore.getOrders().values()) {
            if (order.getUserId().equals(userId)) {
                OrderStatus s = order.getStatus();
                if (s == OrderStatus.PAID || s == OrderStatus.PROCESSING ||
                        s == OrderStatus.SHIPPED || s == OrderStatus.DELIVERED) {
                    for (OrderItem item : order.getItems()) {
                        if (item.getProductId().equals(productId)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    /**
     * User Story 30 & 31: Add review and rating.
     */
    public Review addReview(String userId, String productId, String comment, int rating) {
        // Product existence check
        productService.getProductById(productId);

        // User authentication & profile
        User user = userService.getProfile(userId);

        // US 30 & 31: User must have purchased the product
        if (!hasCustomerPurchasedProduct(userId, productId)) {
            throw new BusinessRuleException("ثبت نظر یا امتیاز تنها برای کاربرانی که این محصول را خریداری کرده‌اند امکان‌پذیر است.");
        }

        // Validate comment
        if (comment == null || comment.isBlank()) {
            throw new ValidationException("متن نظر نباید خالی باشد.");
        }

        Review review = new Review(productId, userId, user.getFullName(), comment, rating);
        dataStore.getReviews().computeIfAbsent(productId, k -> new ArrayList<>()).add(review);
        return review;
    }

    /**
     * User Story 31: Submit rating only (optional comment).
     */
    public Review submitRatingOnly(String userId, String productId, int rating) {
        // Product existence check
        productService.getProductById(productId);

        User user = userService.getProfile(userId);

        if (!hasCustomerPurchasedProduct(userId, productId)) {
            throw new BusinessRuleException("امتیاز دادن به محصول تنها برای خریداران آن کالا مجاز است.");
        }

        Review review = new Review(productId, userId, user.getFullName(), "", rating);
        dataStore.getReviews().computeIfAbsent(productId, k -> new ArrayList<>()).add(review);
        return review;
    }

    /**
     * User Story 32: View reviews for a product. Sensitive user personal details are masked.
     */
    public List<Review> getProductReviews(String productId) {
        productService.getProductById(productId);
        List<Review> list = dataStore.getReviews().get(productId);
        return (list == null) ? Collections.emptyList() : Collections.unmodifiableList(list);
    }
}

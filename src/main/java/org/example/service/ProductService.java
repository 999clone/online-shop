package org.example.service;

import org.example.model.entity.Category;
import org.example.model.entity.Product;
import org.example.model.entity.Review;
import org.example.model.enums.ProductSortOption;
import org.example.model.exception.BusinessRuleException;
import org.example.model.exception.NotFoundException;
import org.example.model.exception.ValidationException;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service managing product catalog, searching, filtering, sorting, and administrative product lifecycle
 * (User Stories 8, 9, 10, 11, 12, 14, 33, 34, 35).
 */
public class ProductService {
    private final InMemoryDataStore dataStore;

    public ProductService(InMemoryDataStore dataStore) {
        this.dataStore = dataStore;
    }

    /**
     * User Story 8: View all active products.
     */
    public List<Product> getActiveProducts() {
        return dataStore.getProducts().values().stream()
                .filter(Product::isActive)
                .filter(p -> p.getPrice() >= 0 && p.getStock() >= 0)
                .collect(Collectors.toList());
    }

    /**
     * User Story 9: View product details.
     */
    public Product getProductById(String productId) {
        if (productId == null || productId.isBlank()) {
            throw new ValidationException("شناسه محصول الزامی است.");
        }
        Product product = dataStore.getProducts().get(productId);
        if (product == null) {
            throw new NotFoundException("محصول مورد نظر با شناسه '" + productId + "' در سیستم وجود ندارد.");
        }
        return product;
    }

    /**
     * User Story 10: Search products. Max query length 100 characters.
     */
    public List<Product> searchProducts(String query) {
        if (query == null || query.isBlank()) {
            return getActiveProducts();
        }
        if (query.trim().length() > 100) {
            throw new ValidationException("عبارت جستجو نباید بیش از ۱۰۰ کاراکتر باشد.");
        }

        String lowerQuery = query.trim().toLowerCase();
        return getActiveProducts().stream()
                .filter(p -> p.getName().toLowerCase().contains(lowerQuery) ||
                        p.getDescription().toLowerCase().contains(lowerQuery) ||
                        p.getBrand().toLowerCase().contains(lowerQuery))
                .collect(Collectors.toList());
    }

    /**
     * User Story 11: Filter products by category, min/max price, brand, rating, and in-stock.
     */
    public List<Product> filterProducts(String categoryId, Double minPrice, Double maxPrice,
                                        String brand, Integer minRating, Boolean inStockOnly) {
        // Validate price bounds
        if (minPrice != null && minPrice < 0) {
            throw new ValidationException("حداقل قیمت نباید منفی باشد.");
        }
        if (maxPrice != null && maxPrice < 0) {
            throw new ValidationException("حداکثر قیمت نباید منفی باشد.");
        }
        if (minPrice != null && maxPrice != null && minPrice > maxPrice) {
            throw new ValidationException("حداقل قیمت نباید بیشتر از حداکثر قیمت باشد.");
        }

        // Validate rating bound
        if (minRating != null && (minRating < 1 || minRating > 5)) {
            throw new ValidationException("امتیاز فیلتر باید بین ۱ تا ۵ باشد.");
        }

        // Validate category if specified
        if (categoryId != null && !categoryId.isBlank()) {
            Category cat = dataStore.getCategories().get(categoryId);
            if (cat == null) {
                throw new NotFoundException("دسته‌بندی مشخص‌شده وجود ندارد.");
            }
        }

        return getActiveProducts().stream()
                .filter(p -> categoryId == null || categoryId.isBlank() || p.getCategoryId().equals(categoryId))
                .filter(p -> minPrice == null || p.getPrice() >= minPrice)
                .filter(p -> maxPrice == null || p.getPrice() <= maxPrice)
                .filter(p -> brand == null || brand.isBlank() || p.getBrand().equalsIgnoreCase(brand.trim()))
                .filter(p -> inStockOnly == null || !inStockOnly || p.getStock() > 0)
                .filter(p -> minRating == null || getAverageRating(p.getId()) >= minRating)
                .collect(Collectors.toList());
    }

    /**
     * User Story 12: Sort products according to defined criteria.
     */
    public List<Product> sortProducts(List<Product> products, ProductSortOption sortOption) {
        if (sortOption == null) {
            throw new ValidationException("گزینه مرتب‌سازی نامعتبر است. فقط گزینه‌های مشخص‌شده قابل انتخاب هستند.");
        }

        List<Product> sortedList = new ArrayList<>(products);
        switch (sortOption) {
            case CHEAPEST:
                sortedList.sort(Comparator.comparingDouble(Product::getPrice));
                break;
            case MOST_EXPENSIVE:
                sortedList.sort(Comparator.comparingDouble(Product::getPrice).reversed());
                break;
            case NEWEST:
                sortedList.sort(Comparator.comparing(Product::getCreatedAt).reversed());
                break;
            case HIGHEST_RATING:
                sortedList.sort(Comparator.comparingDouble((Product p) -> getAverageRating(p.getId())).reversed());
                break;
            case POPULAR:
                // Sorted by number of reviews / popularity
                sortedList.sort(Comparator.comparingInt((Product p) -> getReviewCount(p.getId())).reversed());
                break;
        }
        return sortedList;
    }

    /**
     * User Story 14: View products of a category.
     */
    public List<Product> getProductsByCategory(String categoryId) {
        if (categoryId == null || categoryId.isBlank()) {
            throw new ValidationException("شناسه دسته‌بندی الزامی است.");
        }
        if (!dataStore.getCategories().containsKey(categoryId)) {
            throw new NotFoundException("دسته‌بندی مورد نظر با شناسه '" + categoryId + "' یافت نشد.");
        }
        return getActiveProducts().stream()
                .filter(p -> p.getCategoryId().equals(categoryId))
                .collect(Collectors.toList());
    }

    /**
     * User Story 33: Create product (Admin only).
     */
    public Product createProduct(String name, String description, double price, int stock,
                                 String categoryId, String brand) {
        if (categoryId == null || categoryId.isBlank() || !dataStore.getCategories().containsKey(categoryId)) {
            throw new ValidationException("دسته‌بندی مشخص‌شده برای محصول وجود ندارد یا نامعتبر است.");
        }
        Product newProduct = new Product(name, description, price, stock, categoryId, brand);
        dataStore.getProducts().put(newProduct.getId(), newProduct);
        return newProduct;
    }

    /**
     * User Story 34: Edit product (Admin only).
     */
    public Product updateProduct(String productId, String name, String description, double price,
                                 int stock, String categoryId, String brand) {
        Product product = getProductById(productId);
        if (categoryId == null || categoryId.isBlank() || !dataStore.getCategories().containsKey(categoryId)) {
            throw new ValidationException("دسته‌بندی مشخص‌شده برای ویرایش محصول وجود ندارد.");
        }
        product.updateDetails(name, description, price, stock, categoryId, brand);
        return product;
    }

    /**
     * User Story 35: Deactivate product (Admin only).
     */
    public void deactivateProduct(String productId) {
        Product product = getProductById(productId);
        product.deactivate();
    }

    public void activateProduct(String productId) {
        Product product = getProductById(productId);
        product.activate();
    }

    public double getAverageRating(String productId) {
        List<Review> productReviews = dataStore.getReviews().get(productId);
        if (productReviews == null || productReviews.isEmpty()) {
            return 0.0;
        }
        double sum = 0;
        for (Review r : productReviews) {
            sum += r.getRating();
        }
        return Math.round((sum / productReviews.size()) * 10.0) / 10.0;
    }

    public int getReviewCount(String productId) {
        List<Review> productReviews = dataStore.getReviews().get(productId);
        return (productReviews == null) ? 0 : productReviews.size();
    }

    public List<Product> getAllProductsForAdmin() {
        return new ArrayList<>(dataStore.getProducts().values());
    }
}

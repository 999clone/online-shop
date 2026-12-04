package org.example.service;

import org.example.model.entity.*;
import org.example.model.enums.OrderStatus;
import org.example.model.enums.UserRole;
import org.example.model.value.Address;
import org.example.model.value.OrderItem;
import org.example.model.value.PaymentTransaction;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Thread-safe In-Memory storage repository holding application data in Maps.
 * Belongs to the service layer as requested by project specification.
 */
public class InMemoryDataStore {
    private final Map<String, User> users = new ConcurrentHashMap<>();
    private final Map<String, Category> categories = new ConcurrentHashMap<>();
    private final Map<String, Product> products = new ConcurrentHashMap<>();
    private final Map<String, Cart> carts = new ConcurrentHashMap<>();
    private final Map<String, Order> orders = new ConcurrentHashMap<>();
    private final Map<String, List<Review>> reviews = new ConcurrentHashMap<>();

    public InMemoryDataStore() {
        seedSampleData();
    }

    public static String hashPassword(String password) {
        if (password == null) return "";
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedhash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : encodedhash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("الگوریتم رمزنگاری یافت نشد", e);
        }
    }

    private void seedSampleData() {
        // 1. Seed Categories
        Category cat1 = new Category("cat-1", "لپ‌تاپ و کامپیوتر", "انواع لپ‌تاپ‌های گیمینگ، اداری و شخصی", true);
        Category cat2 = new Category("cat-2", "موبایل و تبلت", "جدیدترین گوشی‌های هوشمند و تبلت‌ها", true);
        Category cat3 = new Category("cat-3", "لوازم جانبی", "کیبورد، ماوس، هندزفری و کابل", true);
        Category cat4 = new Category("cat-4", "کتاب و لوازم‌التحریر", "کتاب‌های مهندسی و هنری (دسته‌بندی خالی تستی)", true);
        categories.put(cat1.getId(), cat1);
        categories.put(cat2.getId(), cat2);
        categories.put(cat3.getId(), cat3);
        categories.put(cat4.getId(), cat4);

        // 2. Seed Users (Admin & Customer)
        User admin = new User("user-admin", "مدیر سیستم", "admin@shop.com", "09120000000",
                hashPassword("admin123"), UserRole.ADMIN, true, LocalDateTime.now());
        User customer = new User("user-cust", "سجاد سارو", "customer@shop.com", "09350000000",
                hashPassword("user123"), UserRole.CUSTOMER, true, LocalDateTime.now());
        
        Address defaultAddr = new Address("addr-1", "سجاد سارو", "09350000000", "ایران",
                "تهران", "خیابان حافظ، روبروی دانشگاه امیرکبیر، پلاک ۱", "1591634311", "منزل", true);
        customer.addAddress(defaultAddr);

        users.put(admin.getId(), admin);
        users.put(customer.getId(), customer);

        // 3. Seed Products
        Product p1 = new Product("prod-1", "لپ‌تاپ ایسوس ZenBook 14", "لپ‌تاپ باریک با پردازنده Core i7 و حافظه 16GB",
                58000000, 10, cat1.getId(), "ASUS");
        Product p2 = new Product("prod-2", "مک‌بوک ایر M2", "مک‌بوک ایر با تراشه قدرتمند M2 و شارژدهی فوق‌العاده",
                69000000, 5, cat1.getId(), "Apple");
        Product p3 = new Product("prod-3", "گوشی موبایل گلکسی S24", "پرچمدار سامسونگ با هوش مصنوعی و دوربین 200 مگاپیکسل",
                52000000, 12, cat2.getId(), "Samsung");
        Product p4 = new Product("prod-4", "آیفون ۱۵ پرو ۲۵۶ گیگابایت", "بدنه تیتانیومی با چیپ A17 Pro و کیفیت خیره‌کننده",
                79000000, 7, cat2.getId(), "Apple");
        Product p5 = new Product("prod-5", "ماوس بی‌سیم لاجیتک MX Master 3S", "ارگونومیک با کلیدهای بی‌صدا و سنسور دقیق",
                4500000, 20, cat3.getId(), "Logitech");
        Product p6 = new Product("prod-6", "کیبورد مکانیکی ریزر BlackWidow", "سوییچ‌های مکانیکی سبز با نورپردازی RGB",
                6200000, 8, cat3.getId(), "Razer");

        products.put(p1.getId(), p1);
        products.put(p2.getId(), p2);
        products.put(p3.getId(), p3);
        products.put(p4.getId(), p4);
        products.put(p5.getId(), p5);
        products.put(p6.getId(), p6);

        // 4. Seed an already delivered/paid order for customer (to test review eligibility)
        List<OrderItem> orderItems = List.of(new OrderItem(p5.getId(), p5.getName(), p5.getPrice(), 1));
        Order pastOrder = new Order("ord-seed-1", customer.getId(), orderItems, defaultAddr,
                p5.getPrice(), OrderStatus.DELIVERED,
                PaymentTransaction.createSuccess(p5.getPrice(), "REF-PAST-12345"),
                LocalDateTime.now().minusDays(5), LocalDateTime.now().minusDays(5));
        orders.put(pastOrder.getId(), pastOrder);

        // 5. Seed a review for p5
        Review review1 = new Review("rev-1", p5.getId(), customer.getId(), customer.getFullName(),
                "کیفیت ساخت عالی است و دست هنگام کار طولانی خسته نمی‌شود.", 5, LocalDateTime.now().minusDays(3));
        List<Review> p5Reviews = new ArrayList<>();
        p5Reviews.add(review1);
        reviews.put(p5.getId(), p5Reviews);
    }

    public Map<String, User> getUsers() {
        return users;
    }

    public Map<String, Category> getCategories() {
        return categories;
    }

    public Map<String, Product> getProducts() {
        return products;
    }

    public Map<String, Cart> getCarts() {
        return carts;
    }

    public Map<String, Order> getOrders() {
        return orders;
    }

    public Map<String, List<Review>> getReviews() {
        return reviews;
    }
}

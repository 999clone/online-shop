package org.example;

import org.example.cli.ConsoleApp;
import org.example.service.*;

import java.util.Scanner;

/**
 * Entry point for the Online Shop Application.
 * Configures dependencies and initializes the CLI Presentation layer.
 */
public class Main {
    public static void main(String[] args) {
        // 1. Initialize In-Memory Data Store with seeded mock data
        InMemoryDataStore dataStore = new InMemoryDataStore();

        // 2. Initialize Service Layer
        UserService userService = new UserService(dataStore);
        ProductService productService = new ProductService(dataStore);
        CategoryService categoryService = new CategoryService(dataStore);
        CartService cartService = new CartService(dataStore, productService);
        OrderService orderService = new OrderService(dataStore, cartService, productService, userService);
        PaymentService paymentService = new PaymentService(dataStore, orderService, productService);
        InventoryService inventoryService = new InventoryService(productService);
        ReviewService reviewService = new ReviewService(dataStore, productService, userService);

        // 3. Initialize Presentation Layer (CLI)
        Scanner scanner = new Scanner(System.in);
        ConsoleApp app = new ConsoleApp(
                userService,
                productService,
                categoryService,
                cartService,
                orderService,
                paymentService,
                inventoryService,
                reviewService,
                scanner
        );

        // 4. Run Application
        app.run();
    }
}

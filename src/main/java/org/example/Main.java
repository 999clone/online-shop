package org.example;

import org.example.cli.ConsoleApp;
import org.example.repository.*;
import org.example.repository.inmemory.*;
import org.example.service.*;
import org.example.service.payment.PaymentGateway;
import org.example.service.payment.SimulatedPaymentGateway;
import org.example.service.security.PasswordHasher;
import org.example.service.security.Sha256PasswordHasher;
import org.example.service.sorting.ProductSortStrategyFactory;

import java.util.Scanner;

/**
 * Entry point for the Online Shop Application.
 * Configures SOLID dependencies and initializes the CLI Presentation layer.
 */
public class Main {
    public static void main(String[] args) {
        PasswordHasher passwordHasher = new Sha256PasswordHasher();
        PaymentGateway paymentGateway = new SimulatedPaymentGateway();

        UserRepository userRepository = new InMemoryUserRepository();
        CategoryRepository categoryRepository = new InMemoryCategoryRepository();
        ProductRepository productRepository = new InMemoryProductRepository();
        CartRepository cartRepository = new InMemoryCartRepository();
        OrderRepository orderRepository = new InMemoryOrderRepository();
        ReviewRepository reviewRepository = new InMemoryReviewRepository();

        new SampleDataSeeder(
                categoryRepository, userRepository, productRepository,
                orderRepository, reviewRepository, passwordHasher
        ).seed();

        UserService userService = new UserService(userRepository, passwordHasher);
        CategoryService categoryService = new CategoryService(categoryRepository);
        ReviewService reviewService = new ReviewService(reviewRepository, orderRepository, productRepository, userService);
        ProductSortStrategyFactory sortStrategyFactory = ProductSortStrategyFactory.createDefault(reviewService);
        ProductService productService = new ProductService(productRepository, categoryRepository, reviewService, sortStrategyFactory);
        CartService cartService = new CartService(cartRepository, productRepository);
        OrderService orderService = new OrderService(orderRepository, cartService, productRepository, userService);
        PaymentService paymentService = new PaymentService(orderService, productRepository, paymentGateway);
        InventoryService inventoryService = new InventoryService(productRepository);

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

        app.run();
    }
}

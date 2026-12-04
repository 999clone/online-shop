package org.example.service;

import org.example.model.entity.Order;
import org.example.model.entity.Product;
import org.example.model.enums.OrderStatus;
import org.example.model.enums.PaymentStatus;
import org.example.model.exception.BusinessRuleException;
import org.example.model.exception.ValidationException;
import org.example.model.value.OrderItem;
import org.example.model.value.PaymentTransaction;

import java.util.UUID;

/**
 * Service managing payment processing, gateway simulation, and payment confirmation
 * (User Stories 23, 24, 25).
 */
public class PaymentService {
    private final InMemoryDataStore dataStore;
    private final OrderService orderService;
    private final ProductService productService;

    public PaymentService(InMemoryDataStore dataStore, OrderService orderService, ProductService productService) {
        this.dataStore = dataStore;
        this.orderService = orderService;
        this.productService = productService;
    }

    /**
     * User Story 23 & 25: Process payment for an order.
     * Simulated gateway transaction. If simulateSuccess is false, triggers User Story 24 (failed payment).
     */
    public PaymentTransaction processPayment(String userId, String orderId, boolean simulateSuccess) {
        Order order = orderService.getOrderDetails(userId, orderId);

        // US 23: A paid order cannot be paid again
        if (order.getStatus() == OrderStatus.PAID) {
            throw new BusinessRuleException("این سفارش قبلاً پرداخت شده است و پرداخت مجدد آن امکان‌پذیر نیست.");
        }

        // Check if order is in payable state (PENDING_PAYMENT or FAILED_PAYMENT)
        if (!order.canBePaid()) {
            throw new BusinessRuleException("این سفارش در وضعیت قابل پرداخت قرار ندارد (وضعیت فعلی: " +
                    order.getStatus().getPersianLabel() + ").");
        }

        double exactOrderAmount = order.getTotalAmount();

        if (simulateSuccess) {
            // Check stock availability again before final deduction
            for (OrderItem item : order.getItems()) {
                Product product = productService.getProductById(item.getProductId());
                if (product.getStock() < item.getQuantity()) {
                    throw new BusinessRuleException("موجودی محصول '" + product.getName() +
                            "' به پایان رسیده است و پرداخت امکان‌پذیر نیست.");
                }
            }

            // Deduct stock upon successful payment
            for (OrderItem item : order.getItems()) {
                Product product = productService.getProductById(item.getProductId());
                product.decreaseStock(item.getQuantity());
            }

            // Create successful transaction (US 25: Gateway reference, exact matching amount)
            String gatewayRef = "GW-TRX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            PaymentTransaction transaction = PaymentTransaction.createSuccess(exactOrderAmount, gatewayRef);

            // Verify and confirm payment (US 25)
            order.markPaid(transaction);
            return transaction;
        } else {
            // US 24: Payment failed
            PaymentTransaction failedTransaction = PaymentTransaction.createFailure(
                    exactOrderAmount, "موجودی حساب کافی نیست یا خطای ارتباط با بانک.");
            order.markPaymentFailed(failedTransaction);
            return failedTransaction;
        }
    }

    /**
     * User Story 25: Explicit verification of payment callback.
     */
    public boolean verifyAndConfirmPayment(String orderId, PaymentTransaction transaction) {
        Order order = orderService.getOrderById(orderId);
        if (order.getStatus() == OrderStatus.PAID) {
            throw new BusinessRuleException("این پرداخت قبلاً تأیید و ثبت شده است.");
        }
        if (transaction.getStatus() != PaymentStatus.SUCCESS) {
            return false;
        }
        if (Double.compare(transaction.getAmount(), order.getTotalAmount()) != 0) {
            throw new BusinessRuleException("مبلغ تراکنش با مبلغ سفارش مغایرت دارد.");
        }
        order.markPaid(transaction);
        return true;
    }
}

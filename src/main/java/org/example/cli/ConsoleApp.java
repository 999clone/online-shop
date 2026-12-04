package org.example.cli;

import org.example.model.entity.*;
import org.example.model.enums.OrderStatus;
import org.example.model.enums.PaymentStatus;
import org.example.model.enums.ProductSortOption;
import org.example.model.enums.UserRole;
import org.example.model.exception.DomainException;
import org.example.model.value.Address;
import org.example.model.value.CartItem;
import org.example.model.value.OrderItem;
import org.example.model.value.PaymentTransaction;
import org.example.service.*;

import java.util.List;
import java.util.Scanner;

/**
 * Presentation Layer (CLI) managing user interactions, menus, and views
 * for Guest, Customer, and Administrator roles.
 */
public class ConsoleApp {
    private final UserService userService;
    private final ProductService productService;
    private final CategoryService categoryService;
    private final CartService cartService;
    private final OrderService orderService;
    private final PaymentService paymentService;
    private final InventoryService inventoryService;
    private final ReviewService reviewService;
    private final InputHelper input;

    private User currentUser = null; // null means Guest mode

    public ConsoleApp(UserService userService, ProductService productService,
                      CategoryService categoryService, CartService cartService,
                      OrderService orderService, PaymentService paymentService,
                      InventoryService inventoryService, ReviewService reviewService,
                      Scanner scanner) {
        this.userService = userService;
        this.productService = productService;
        this.categoryService = categoryService;
        this.cartService = cartService;
        this.orderService = orderService;
        this.paymentService = paymentService;
        this.inventoryService = inventoryService;
        this.reviewService = reviewService;
        this.input = new InputHelper(scanner);
    }

    public void run() {
        System.out.println("==========================================================");
        System.out.println("      به سامانه فروشگاه آنلاین خوش آمدید      ");
        System.out.println("==========================================================");

        boolean running = true;
        while (running) {
            try {
                if (currentUser == null) {
                    running = handleGuestMenu();
                } else if (currentUser.getRole() == UserRole.CUSTOMER) {
                    running = handleCustomerMenu();
                } else if (currentUser.getRole() == UserRole.ADMIN) {
                    running = handleAdminMenu();
                }
            } catch (DomainException e) {
                System.out.println("\n⚠️ خطای دامنه: " + e.getMessage() + "\n");
            } catch (Exception e) {
                System.out.println("\n❌ خطای پیش‌بینی‌نشده: " + e.getMessage() + "\n");
            }
        }
        System.out.println("\nاز استفاده شما از فروشگاه آنلاین متشکریم. خدانگهدار!");
    }

    // ==========================================
    // 1. GUEST MENU (مهمان)
    // ==========================================
    private boolean handleGuestMenu() {
        System.out.println("\n--- [منوی اصلی - کاربر مهمان] ---");
        System.out.println("1. مشاهده کاتالوگ محصولات (US 8)");
        System.out.println("2. مشاهده جزئیات یک محصول (US 9)");
        System.out.println("3. جستجوی محصولات (US 10)");
        System.out.println("4. فیلتر محصولات (US 11)");
        System.out.println("5. مرتب‌سازی محصولات (US 12)");
        System.out.println("6. مشاهده دسته‌بندی‌ها (US 13)");
        System.out.println("7. مشاهده محصولات یک دسته‌بندی (US 14)");
        System.out.println("8. ثبت‌نام در فروشگاه (US 1)");
        System.out.println("9. ورود به حساب کاربری (US 2)");
        System.out.println("10. فراموشی رمز عبور (بازیابی) (US 4)");
        System.out.println("0. خروج از برنامه");

        int choice = input.readInt("گزینه مورد نظر را انتخاب کنید", 0, 10);
        switch (choice) {
            case 1 -> showProductCatalog(productService.getActiveProducts());
            case 2 -> showProductDetails();
            case 3 -> searchProducts();
            case 4 -> filterProducts();
            case 5 -> sortProducts();
            case 6 -> showCategories();
            case 7 -> showProductsInCategory();
            case 8 -> register();
            case 9 -> login();
            case 10 -> forgotPassword();
            case 0 -> { return false; }
        }
        return true;
    }

    // ==========================================
    // 2. CUSTOMER MENU (مشتری)
    // ==========================================
    private boolean handleCustomerMenu() {
        System.out.println("\n--- [پنل مشتری: " + currentUser.getFullName() + "] ---");
        System.out.println("1. مرور کاتالوگ و جزئیات محصولات (US 8-12)");
        System.out.println("2. مدیریت سبد خرید (مشاهده، افزودن، تغییر، حذف، خالی کردن) (US 15-19)");
        System.out.println("3. ثبت سفارش و نهایی‌سازی خرید (Checkout) (US 20-22)");
        System.out.println("4. پرداخت سفارش در انتظار (US 23-25)");
        System.out.println("5. پیگیری و تاریخچه سفارش‌ها (US 26-27)");
        System.out.println("6. ثبت نظر و امتیاز برای خرید قبلی (US 30-31)");
        System.out.println("7. مدیریت پروفایل و آدرس‌ها (US 5-7)");
        System.out.println("8. خروج از حساب کاربری (Logout) (US 3)");
        System.out.println("0. خروج کامل از برنامه");

        int choice = input.readInt("گزینه مورد نظر را انتخاب کنید", 0, 8);
        switch (choice) {
            case 1 -> browseProductsCustomer();
            case 2 -> manageCart();
            case 3 -> checkout();
            case 4 -> payOrder();
            case 5 -> viewOrders();
            case 6 -> submitReviewAndRating();
            case 7 -> manageProfileAndAddresses();
            case 8 -> logout();
            case 0 -> { return false; }
        }
        return true;
    }

    // ==========================================
    // 3. ADMIN MENU (مدیر)
    // ==========================================
    private boolean handleAdminMenu() {
        System.out.println("\n--- [پنل مدیریت سامانه - " + currentUser.getFullName() + "] ---");
        System.out.println("1. مشاهده موجودی انبار کالاها (US 28)");
        System.out.println("2. افزایش یا کاهش موجودی کالا (US 29)");
        System.out.println("3. ایجاد و ثبت محصول جدید (US 33)");
        System.out.println("4. ویرایش مشخصات محصول (US 34)");
        System.out.println("5. غیرفعال‌سازی محصول (US 35)");
        System.out.println("6. فعال‌سازی مجدد محصول");
        System.out.println("7. مدیریت سفارش‌های فروشگاه (US 36)");
        System.out.println("8. ایجاد دسته‌بندی جدید");
        System.out.println("9. خروج از حساب کاربری (Logout) (US 3)");
        System.out.println("0. خروج کامل از برنامه");

        int choice = input.readInt("گزینه مورد نظر را انتخاب کنید", 0, 9);
        switch (choice) {
            case 1 -> viewInventory();
            case 2 -> adjustInventory();
            case 3 -> createProduct();
            case 4 -> editProduct();
            case 5 -> deactivateProduct();
            case 6 -> activateProduct();
            case 7 -> manageOrdersAdmin();
            case 8 -> createCategory();
            case 9 -> logout();
            case 0 -> { return false; }
        }
        return true;
    }

    // ==========================================
    // ACTION HANDLERS
    // ==========================================

    private void register() {
        System.out.println("\n-- ثبت‌نام حساب جدید (US 1) --");
        String fullName = input.readString("نام و نام خانوادگی");
        String email = input.readString("ایمیل (یا اینتر برای خالی)");
        String phone = input.readString("شماره موبایل (یا اینتر برای خالی)");
        String pass = input.readString("رمز عبور");

        User u = userService.register(fullName, email, phone, pass, UserRole.CUSTOMER);
        System.out.println("✅ ثبت‌نام با موفقیت انجام شد! حساب کاربری برای شما ایجاد گردید.");
        System.out.println("شناسه کاربری شما: " + u.getId());
    }

    private void login() {
        System.out.println("\n-- ورود به حساب کاربری (US 2) --");
        String contact = input.readString("ایمیل یا شماره موبایل");
        String pass = input.readString("رمز عبور");

        this.currentUser = userService.login(contact, pass);
        System.out.println("✅ خوش آمدید، " + currentUser.getFullName() + "! ورود شما موفقیت‌آمیز بود.");
    }

    private void logout() {
        // User Story 3: Logout
        System.out.println("✅ کاربر " + currentUser.getFullName() + " با موفقیت از سیستم خارج شد (US 3).");
        this.currentUser = null;
    }

    private void forgotPassword() {
        System.out.println("\n-- بازیابی رمز عبور (US 4) --");
        String contact = input.readString("ایمیل یا شماره موبایل ثبت شده در سیستم");
        String newPass = input.readString("رمز عبور جدید");

        userService.resetPassword(contact, newPass);
        System.out.println("✅ رمز عبور با موفقیت به‌روزرسانی شد. اکنون می‌توانید وارد شوید.");
    }

    private void showProductCatalog(List<Product> products) {
        System.out.println("\n-- فهرست محصولات فعال (US 8) --");
        if (products.isEmpty()) {
            System.out.println("هیچ محصول فعالی در فروشگاه یافت نشد.");
            return;
        }
        printProductTable(products);
    }

    private void showProductDetails() {
        System.out.println("\n-- مشاهده جزئیات محصول (US 9) --");
        String pid = input.readString("شناسه محصول (مثلاً prod-1)");
        Product p = productService.getProductById(pid);

        double avgRating = productService.getAverageRating(pid);
        int reviewCount = productService.getReviewCount(pid);

        System.out.println("--------------------------------------------------");
        System.out.println("شناسه: " + p.getId());
        System.out.println("نام: " + p.getName());
        System.out.println("برند: " + p.getBrand());
        System.out.println("توضیحات: " + p.getDescription());
        System.out.println("قیمت: " + String.format("%,.0f", p.getPrice()) + " تومان");
        System.out.println("موجودی در انبار: " + p.getStock() + " عدد");
        System.out.println("وضعیت: " + (p.isActive() ? "فعال و قابل خرید" : "غیرفعال"));
        System.out.println("میانگین امتیاز: " + (avgRating > 0 ? avgRating + "/5" : "هنوز امتیازی ثبت نشده") + " (" + reviewCount + " نظر)");
        System.out.println("--------------------------------------------------");

        // Show reviews if any (US 32)
        List<Review> reviews = reviewService.getProductReviews(pid);
        if (!reviews.isEmpty()) {
            System.out.println("💬 نظرات خریداران (اطلاعات هویتی محافظت شده - US 32):");
            for (Review r : reviews) {
                System.out.println("  " + r);
            }
        }
    }

    private void searchProducts() {
        System.out.println("\n-- جستجوی محصولات (US 10) --");
        String q = input.readString("عبارت مورد نظر برای جستجو (حداکثر ۱۰۰ کاراکتر)");
        List<Product> results = productService.searchProducts(q);
        if (results.isEmpty()) {
            System.out.println("🔍 نتیجه‌ای برای عبارت '" + q + "' یافت نشد.");
        } else {
            System.out.println("✅ " + results.size() + " محصول مرتبط یافت شد:");
            printProductTable(results);
        }
    }

    private void filterProducts() {
        System.out.println("\n-- فیلتر پیشرفته محصولات (US 11) --");
        String categoryId = input.readOptionalString("شناسه دسته‌بندی (مثلاً cat-1)", null);
        Double minPrice = input.readOptionalDouble("حداقل قیمت", 0.0);
        Double maxPrice = input.readOptionalDouble("حداکثر قیمت", 0.0);
        String brand = input.readOptionalString("نام برند", null);
        Integer minRating = input.readOptionalInt("حداقل امتیاز (۱ تا ۵)", 1, 5);
        boolean inStockOnly = input.readBoolean("فقط کالاهای دارای موجودی انبار؟");

        List<Product> filtered = productService.filterProducts(categoryId, minPrice, maxPrice, brand, minRating, inStockOnly);
        if (filtered.isEmpty()) {
            System.out.println("محصولی با فیلترهای مشخص‌شده یافت نشد.");
        } else {
            System.out.println("✅ " + filtered.size() + " محصول منطبق بر فیلتر:");
            printProductTable(filtered);
        }
    }

    private void sortProducts() {
        System.out.println("\n-- مرتب‌سازی محصولات (US 12) --");
        System.out.println("1. ارزان‌ترین");
        System.out.println("2. گران‌ترین");
        System.out.println("3. جدیدترین");
        System.out.println("4. بیشترین امتیاز");
        System.out.println("5. محبوب‌ترین");

        int choice = input.readInt("معیار مرتب‌سازی", 1, 5);
        ProductSortOption opt = switch (choice) {
            case 1 -> ProductSortOption.CHEAPEST;
            case 2 -> ProductSortOption.MOST_EXPENSIVE;
            case 3 -> ProductSortOption.NEWEST;
            case 4 -> ProductSortOption.HIGHEST_RATING;
            case 5 -> ProductSortOption.POPULAR;
            default -> throw new IllegalStateException();
        };

        List<Product> sorted = productService.sortProducts(productService.getActiveProducts(), opt);
        System.out.println("✅ محصولات مرتب‌شده بر اساس [" + opt.getPersianLabel() + "]:");
        printProductTable(sorted);
    }

    private void showCategories() {
        System.out.println("\n-- فهرست دسته‌بندی‌های فعال (US 13) --");
        List<Category> cats = categoryService.getActiveCategories();
        for (Category c : cats) {
            System.out.println("• [" + c.getId() + "] " + c.getName() + " - " + c.getDescription());
        }
    }

    private void showProductsInCategory() {
        System.out.println("\n-- مشاهده محصولات یک دسته‌بندی (US 14) --");
        showCategories();
        String catId = input.readString("شناسه دسته‌بندی را وارد کنید");
        List<Product> prods = productService.getProductsByCategory(catId);
        if (prods.isEmpty()) {
            System.out.println("ℹ️ در این دسته‌بندی هیچ محصول فعالی یافت نشد.");
        } else {
            printProductTable(prods);
        }
    }

    private void browseProductsCustomer() {
        System.out.println("\n1. کاتالوگ کامل | 2. مشاهده جزئیات | 3. جستجو | 4. فیلتر | 5. مرتب‌سازی | 6. دسته‌بندی‌ها");
        int sub = input.readInt("انتخاب", 1, 6);
        switch (sub) {
            case 1 -> showProductCatalog(productService.getActiveProducts());
            case 2 -> showProductDetails();
            case 3 -> searchProducts();
            case 4 -> filterProducts();
            case 5 -> sortProducts();
            case 6 -> showProductsInCategory();
        }
    }

    private void manageCart() {
        System.out.println("\n--- [مدیریت سبد خرید (US 15-19)] ---");
        System.out.println("1. مشاهده سبد خرید (US 16)");
        System.out.println("2. افزودن محصول به سبد (US 15)");
        System.out.println("3. تغییر تعداد محصول در سبد (US 17)");
        System.out.println("4. حذف محصول از سبد (US 18)");
        System.out.println("5. خالی کردن کامل سبد خرید (US 19)");
        System.out.println("0. بازگشت");

        int choice = input.readInt("انتخاب", 0, 5);
        switch (choice) {
            case 1 -> viewCart();
            case 2 -> {
                showProductCatalog(productService.getActiveProducts());
                String pid = input.readString("شناسه محصول");
                int qty = input.readInt("تعداد درخواستی", 1, 100);
                cartService.addToCart(currentUser.getId(), pid, qty);
                System.out.println("✅ محصول به سبد خرید افزوده شد.");
                viewCart();
            }
            case 3 -> {
                viewCart();
                String pid = input.readString("شناسه محصول در سبد");
                int qty = input.readInt("تعداد جدید", 1, 100);
                cartService.updateItemQuantity(currentUser.getId(), pid, qty);
                System.out.println("✅ تعداد محصول در سبد به‌روزرسانی شد.");
                viewCart();
            }
            case 4 -> {
                viewCart();
                String pid = input.readString("شناسه محصول برای حذف");
                cartService.removeFromCart(currentUser.getId(), pid);
                System.out.println("✅ محصول از سبد خرید حذف شد.");
                viewCart();
            }
            case 5 -> {
                cartService.clearCart(currentUser.getId());
                System.out.println("✅ سبد خرید کاملاً خالی شد. تعداد و مبلغ کل به صفر تغییر یافت.");
            }
        }
    }

    private void viewCart() {
        Cart cart = cartService.getOrCreateCart(currentUser.getId());
        System.out.println("\n🛒 -- سبد خرید کاربر: " + currentUser.getFullName() + " (US 16) --");
        if (cart.isEmpty()) {
            System.out.println("سبد خرید شما خالی است.");
            return;
        }
        for (CartItem ci : cart.getItems()) {
            System.out.println("• [" + ci.getProductId() + "] " + ci.getProductName() +
                    " | تعداد: " + ci.getQuantity() +
                    " | قیمت واحد: " + String.format("%,.0f", ci.getUnitPrice()) + " تومان" +
                    " | جمع: " + String.format("%,.0f", ci.getSubtotal()) + " تومان");
        }
        System.out.println("--------------------------------------------------");
        System.out.println("💰 مبلغ کل محاسبه شده توسط سیستم: " + String.format("%,.0f", cart.getTotalPrice()) + " تومان");
    }

    private void checkout() {
        System.out.println("\n-- شروع فرایند خرید و ثبت سفارش (US 20-22) --");
        Cart cart = cartService.getOrCreateCart(currentUser.getId());
        if (cart.isEmpty()) {
            System.out.println("⚠️ سبد خرید شما خالی است! ابتدا محصولی اضافه کنید.");
            return;
        }

        // Address selection (US 21)
        List<Address> addresses = currentUser.getAddresses();
        if (addresses.isEmpty()) {
            System.out.println("⚠️ شما هنوز آدرس ارسالی ثبت نکرده‌اید. لطفاً ابتدا از منوی آدرس‌ها یک آدرس اضافه کنید.");
            return;
        }

        System.out.println("📍 آدرس‌های ارسال شما:");
        for (int i = 0; i < addresses.size(); i++) {
            System.out.println((i + 1) + ". " + addresses.get(i));
        }

        int addrIndex = input.readInt("شماره آدرس مورد نظر را انتخاب کنید", 1, addresses.size()) - 1;
        String addressId = addresses.get(addrIndex).getId();

        Order order = orderService.checkout(currentUser.getId(), addressId);
        System.out.println("\n✅ سفارش شما با موفقیت ثبت شد و در انتظار پرداخت قرار گرفت!");
        System.out.println("شماره سفارش: " + order.getId());
        System.out.println("مبلغ نهایی سفارش (محاسبه سیستمی): " + String.format("%,.0f", order.getTotalAmount()) + " تومان");
        System.out.println("وضعیت: " + order.getStatus().getPersianLabel());

        boolean payNow = input.readBoolean("آیا تمایل دارید اکنون پرداخت را انجام دهید؟");
        if (payNow) {
            executePayment(order.getId());
        }
    }

    private void payOrder() {
        System.out.println("\n-- پرداخت سفارش‌های پرداخت‌نشده (US 23-25) --");
        List<Order> orders = orderService.getCustomerOrders(currentUser.getId());
        List<Order> payable = orders.stream().filter(Order::canBePaid).toList();

        if (payable.isEmpty()) {
            System.out.println("شما هیچ سفارشی در انتظار پرداخت ندارید.");
            return;
        }

        System.out.println("سفارش‌های قابل پرداخت:");
        for (Order o : payable) {
            System.out.println("• شناسه: " + o.getId() + " | مبلغ: " + String.format("%,.0f", o.getTotalAmount()) +
                    " تومان | وضعیت: " + o.getStatus().getPersianLabel());
        }

        String orderId = input.readString("شناسه سفارش را برای پرداخت وارد کنید");
        executePayment(orderId);
    }

    private void executePayment(String orderId) {
        System.out.println("\n💳 شبیه‌سازی درگاه پرداخت بانکی:");
        System.out.println("1. پرداخت موفقیت‌آمیز (تراکنش تأیید شده)");
        System.out.println("2. شبیه‌سازی پرداخت ناموفق (عدم موجودی یا خطای کارت)");

        int choice = input.readInt("نتیجه شبیه‌سازی", 1, 2);
        boolean simulateSuccess = (choice == 1);

        PaymentTransaction trx = paymentService.processPayment(currentUser.getId(), orderId, simulateSuccess);
        if (trx.getStatus() == PaymentStatus.SUCCESS) {
            System.out.println("✅ پرداخت با موفقیت انجام شد و سفارش نهایی گردید!");
            System.out.println("کد پیگیری درگاه: " + trx.getGatewayReference());
            System.out.println("موجودی انبار کالاها با موفقیت کسر شد.");
        } else {
            System.out.println("❌ پرداخت ناموفق بود: " + trx.getFailureReason());
            System.out.println("سفارش شما در حالت 'پرداخت ناموفق' باقی ماند و می‌توانید مجدداً اقدام به پرداخت کنید (US 24).");
        }
    }

    private void viewOrders() {
        System.out.println("\n-- تاریخچه سفارش‌های من (US 26) --");
        List<Order> orders = orderService.getCustomerOrders(currentUser.getId());
        if (orders.isEmpty()) {
            System.out.println("شما تا کنون سفارشی ثبت نکرده‌اید.");
            return;
        }

        for (Order o : orders) {
            System.out.println("--------------------------------------------------");
            System.out.println("شماره سفارش: " + o.getId());
            System.out.println("تاریخ ثبت: " + o.getCreatedAt());
            System.out.println("مبلغ کل: " + String.format("%,.0f", o.getTotalAmount()) + " تومان");
            System.out.println("وضعیت فعلی: " + o.getStatus().getPersianLabel());
            System.out.println("آدرس گیرنده: " + o.getShippingAddress().getTitle() + " (" + o.getShippingAddress().getCity() + ")");
        }

        boolean inspect = input.readBoolean("\nآیا مایل به مشاهده جزئیات کامل یک سفارش هستید؟ (US 27)");
        if (inspect) {
            String oid = input.readString("شناسه سفارش مورد نظر");
            Order o = orderService.getOrderDetails(currentUser.getId(), oid);
            System.out.println("\n📄 جزئیات فاکتور سفارش #" + o.getId());
            System.out.println("وضعیت: " + o.getStatus().getPersianLabel());
            System.out.println("آدرس کامل تحویل: " + o.getShippingAddress());
            System.out.println("اقلام سفارش:");
            for (OrderItem oi : o.getItems()) {
                System.out.println("  - " + oi);
            }
            System.out.println("جمع نهایی: " + String.format("%,.0f", o.getTotalAmount()) + " تومان");
            if (o.getPaymentTransaction() != null) {
                System.out.println("اطلاعات پرداخت: " + o.getPaymentTransaction().toMaskedString());
            }
        }
    }

    private void submitReviewAndRating() {
        System.out.println("\n-- ثبت نظر و امتیاز برای کالای خریداری‌شده (US 30-31) --");
        showProductCatalog(productService.getActiveProducts());
        String pid = input.readString("شناسه محصول مورد نظر");

        int rating = input.readInt("امتیاز شما به کیفیت این محصول (۱ تا ۵)", 1, 5);
        String comment = input.readString("متن نظر و تجربه کاربری شما (حداکثر ۵۰۰ کاراکتر)");

        Review r = reviewService.addReview(currentUser.getId(), pid, comment, rating);
        System.out.println("✅ نظر شما با موفقیت ثبت شد:");
        System.out.println(r);
    }

    private void manageProfileAndAddresses() {
        System.out.println("\n--- [پروفایل و آدرس‌ها (US 5-7)] ---");
        System.out.println("1. مشاهده اطلاعات پروفایل (بدون نمایش رمز عبور) (US 5)");
        System.out.println("2. ویرایش اطلاعات پروفایل (US 6)");
        System.out.println("3. مشاهده آدرس‌ها (US 7)");
        System.out.println("4. افزودن آدرس جدید (US 7)");
        System.out.println("5. ویرایش یک آدرس (US 7)");
        System.out.println("6. حذف یک آدرس (US 7)");
        System.out.println("0. بازگشت");

        int choice = input.readInt("انتخاب", 0, 6);
        switch (choice) {
            case 1 -> {
                User u = userService.getProfile(currentUser.getId());
                System.out.println("👤 مشخصات پروفایل:");
                System.out.println("نام: " + u.getFullName());
                System.out.println("ایمیل: " + (u.getEmail() != null ? u.getEmail() : "(ثبت نشده)"));
                System.out.println("شماره موبایل: " + (u.getPhoneNumber() != null ? u.getPhoneNumber() : "(ثبت نشده)"));
                System.out.println("نقش: " + u.getRole());
                System.out.println("رمز عبور: [محرمانه و رمزنگاری‌شده - مطابق US 5 نمایش داده نمی‌شود]");
            }
            case 2 -> {
                String newName = input.readString("نام کامل جدید");
                String newEmail = input.readString("ایمیل جدید (یا خالی)");
                String newPhone = input.readString("شماره موبایل جدید (یا خالی)");
                this.currentUser = userService.updateProfile(currentUser.getId(), newName, newEmail, newPhone);
                System.out.println("✅ پروفایل با موفقیت ویرایش شد.");
            }
            case 3 -> {
                List<Address> addrs = userService.getUserAddresses(currentUser.getId());
                if (addrs.isEmpty()) {
                    System.out.println("هیچ آدرسی ثبت نشده است.");
                } else {
                    for (Address a : addrs) {
                        System.out.println("• [" + a.getId() + "] " + a);
                    }
                }
            }
            case 4 -> {
                String title = input.readString("عنوان آدرس (مثلاً منزل، محل کار)");
                String recipient = input.readString("نام گیرنده");
                String phone = input.readString("شماره تماس");
                String country = input.readString("کشور");
                String city = input.readString("شهر");
                String street = input.readString("آدرس دقیق پستی");
                String postal = input.readString("کد پستی ۱۰ رقمی");
                boolean isDef = input.readBoolean("به عنوان آدرس پیش‌فرض تنظیم شود؟");

                Address addr = new Address(recipient, phone, country, city, street, postal, title, isDef);
                userService.addAddress(currentUser.getId(), addr);
                System.out.println("✅ آدرس با موفقیت اضافه شد.");
            }
            case 5 -> {
                List<Address> addrs = userService.getUserAddresses(currentUser.getId());
                for (Address a : addrs) {
                    System.out.println("• [" + a.getId() + "] " + a);
                }
                String aid = input.readString("شناسه آدرس مورد نظر برای ویرایش");
                String title = input.readString("عنوان آدرس جدید");
                String recipient = input.readString("نام گیرنده جدید");
                String phone = input.readString("شماره تماس جدید");
                String country = input.readString("کشور");
                String city = input.readString("شهر");
                String street = input.readString("آدرس دقیق");
                String postal = input.readString("کد پستی");
                boolean isDef = input.readBoolean("آدرس پیش‌فرض؟");

                Address updated = new Address(aid, recipient, phone, country, city, street, postal, title, isDef);
                userService.updateAddress(currentUser.getId(), aid, updated);
                System.out.println("✅ آدرس با موفقیت به‌روزرسانی شد.");
            }
            case 6 -> {
                List<Address> addrs = userService.getUserAddresses(currentUser.getId());
                for (Address a : addrs) {
                    System.out.println("• [" + a.getId() + "] " + a);
                }
                String aid = input.readString("شناسه آدرس مورد نظر برای حذف");
                userService.removeAddress(currentUser.getId(), aid);
                System.out.println("✅ آدرس حذف شد.");
            }
        }
    }

    // ==========================================
    // ADMIN ACTIONS
    // ==========================================

    private void viewInventory() {
        System.out.println("\n📦 -- گزارش موجودی انبار فروشگاه (US 28) --");
        List<Product> list = inventoryService.getInventoryList();
        for (Product p : list) {
            System.out.println("• [" + p.getId() + "] " + p.getName() + " (" + p.getBrand() +
                    ") | موجودی: " + p.getStock() + " عدد | قیمت: " + String.format("%,.0f", p.getPrice()) +
                    " تومان | وضعیت: " + (p.isActive() ? "فعال" : "غیرفعال"));
        }
    }

    private void adjustInventory() {
        viewInventory();
        System.out.println("\n-- تغییر موجودی کالا (US 29) --");
        String pid = input.readString("شناسه محصول");
        int delta = input.readInt("میزان تغییر (عدد مثبت برای افزایش، عدد منفی برای کاهش)", -1000, 1000);
        Product updated = inventoryService.adjustStock(pid, delta);
        System.out.println("✅ موجودی کالا به‌روزرسانی شد. موجودی جدید: " + updated.getStock() + " عدد");
    }

    private void createProduct() {
        System.out.println("\n-- ایجاد محصول جدید (US 33) --");
        showCategories();
        String catId = input.readString("شناسه دسته‌بندی محصول");
        String name = input.readString("نام محصول");
        String desc = input.readString("توضیحات محصول");
        String brand = input.readString("برند");
        double price = input.readDouble("قیمت به تومان (نباید منفی باشد)", 0.0);
        int stock = input.readInt("موجودی اولیه در انبار", 0, 10000);

        Product p = productService.createProduct(name, desc, price, stock, catId, brand);
        System.out.println("✅ محصول با موفقیت ایجاد شد! شناسه تخصیص داده شده: " + p.getId());
    }

    private void editProduct() {
        System.out.println("\n-- ویرایش مشخصات محصول (US 34) --");
        viewInventory();
        String pid = input.readString("شناسه محصول برای ویرایش");
        Product p = productService.getProductById(pid);

        String name = input.readOptionalString("نام جدید", p.getName());
        String desc = input.readOptionalString("توضیحات جدید", p.getDescription());
        String brand = input.readOptionalString("برند جدید", p.getBrand());
        Double price = input.readOptionalDouble("قیمت جدید", 0.0);
        Integer stock = input.readOptionalInt("موجودی جدید", 0, 10000);
        String catId = input.readOptionalString("شناسه دسته‌بندی جدید", p.getCategoryId());

        productService.updateProduct(pid, name, desc, (price != null ? price : p.getPrice()),
                (stock != null ? stock : p.getStock()), catId, brand);
        System.out.println("✅ محصول با موفقیت ویرایش شد.");
    }

    private void deactivateProduct() {
        System.out.println("\n-- غیرفعال‌سازی محصول (US 35) --");
        viewInventory();
        String pid = input.readString("شناسه محصول جهت غیرفعال‌سازی");
        productService.deactivateProduct(pid);
        System.out.println("✅ محصول با موفقیت غیرفعال شد و دیگر در نتایج جستجو و خرید مشتریان نمایش داده نمی‌شود.");
    }

    private void activateProduct() {
        System.out.println("\n-- فعال‌سازی مجدد محصول --");
        viewInventory();
        String pid = input.readString("شناسه محصول جهت فعال‌سازی");
        productService.activateProduct(pid);
        System.out.println("✅ محصول مجدداً فعال شد.");
    }

    private void manageOrdersAdmin() {
        System.out.println("\n--- [مدیریت و نظارت بر سفارش‌ها (US 36)] ---");
        System.out.println("فیلتر سفارش‌ها بر اساس وضعیت:");
        System.out.println("1. همه سفارش‌ها");
        System.out.println("2. در انتظار پرداخت");
        System.out.println("3. پرداخت‌شده");
        System.out.println("4. پرداخت ناموفق");
        System.out.println("5. تحویل داده شده");

        int choice = input.readInt("انتخاب فیلتر", 1, 5);
        OrderStatus filter = switch (choice) {
            case 2 -> OrderStatus.PENDING_PAYMENT;
            case 3 -> OrderStatus.PAID;
            case 4 -> OrderStatus.FAILED_PAYMENT;
            case 5 -> OrderStatus.DELIVERED;
            default -> null;
        };

        List<Order> orders = orderService.getAllOrdersForAdmin(filter);
        if (orders.isEmpty()) {
            System.out.println("سفارشی با این وضعیت یافت نشد.");
            return;
        }

        System.out.println("\n📋 لیست سفارش‌ها (" + orders.size() + " مورد):");
        for (Order o : orders) {
            System.out.println("--------------------------------------------------");
            System.out.println("سفارش: " + o.getId() + " | کاربر: " + o.getUserId() +
                    " | تاریخ: " + o.getCreatedAt() + " | وضعیت: " + o.getStatus().getPersianLabel());
            System.out.println("مبلغ کل: " + String.format("%,.0f", o.getTotalAmount()) + " تومان");
            if (o.getPaymentTransaction() != null) {
                // US 36: Sensitive payment info masked
                System.out.println("تراکنش پرداخت (اطلاعات حساس محافظت‌شده): " + o.getPaymentTransaction().toMaskedString());
            }
        }
    }

    private void createCategory() {
        System.out.println("\n-- ایجاد دسته‌بندی جدید --");
        String name = input.readString("نام دسته‌بندی");
        String desc = input.readString("توضیحات");
        Category cat = categoryService.createCategory(name, desc);
        System.out.println("✅ دسته‌بندی با شناسه '" + cat.getId() + "' با موفقیت ایجاد شد.");
    }

    private void printProductTable(List<Product> products) {
        System.out.println("---------------------------------------------------------------------------------------");
        System.out.printf("%-10s | %-28s | %-12s | %-15s | %-8s%n", "شناسه", "نام محصول", "برند", "قیمت (تومان)", "موجودی");
        System.out.println("---------------------------------------------------------------------------------------");
        for (Product p : products) {
            System.out.printf("%-10s | %-28s | %-12s | %-15s | %-8d%n",
                    p.getId(),
                    (p.getName().length() > 27 ? p.getName().substring(0, 24) + "..." : p.getName()),
                    p.getBrand(),
                    String.format("%,.0f", p.getPrice()),
                    p.getStock());
        }
        System.out.println("---------------------------------------------------------------------------------------");
    }
}

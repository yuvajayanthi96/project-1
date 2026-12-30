package com.mivorashop.main;

import com.mivorashop.dao.CategoryDAO;
import com.mivorashop.dao.HqlReportDAO;
import com.mivorashop.dao.OrderDAO;
import com.mivorashop.dao.ProductDAO;
import com.mivorashop.dao.TagDAO;
import com.mivorashop.dao.UserDAO;
import com.mivorashop.dto.CategoryStatsDTO;
import com.mivorashop.entity.Category;
import com.mivorashop.entity.Order;
import com.mivorashop.entity.OrderItem;
import com.mivorashop.entity.OrderStatus;
import com.mivorashop.entity.Product;
import com.mivorashop.entity.Tag;
import com.mivorashop.entity.User;
import com.mivorashop.entity.UserProfile;
import com.mivorashop.entity.UserRole;
import com.mivorashop.service.CatalogService;
import com.mivorashop.service.OrderService;
import com.mivorashop.service.UserService;
import com.mivorashop.util.HibernateUtil;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class MivorashopApplication {

    private static final Scanner scanner = new Scanner(System.in);
    private static final UserService userService = new UserService();
    private static final CatalogService catalogService = new CatalogService();
    private static final OrderService orderService = new OrderService();
    private static final CategoryDAO categoryDAO = new CategoryDAO();
    private static final TagDAO tagDAO = new TagDAO();
    private static final ProductDAO productDAO = new ProductDAO();
    private static final UserDAO userDAO = new UserDAO();
    private static final OrderDAO orderDAO = new OrderDAO();
    private static final HqlReportDAO reportDAO = new HqlReportDAO();

    public static void main(String[] args) {
        try {
            HibernateUtil.getSessionFactory();
            System.out.println("\nMIVORASHOP - Interactive Hibernate Console");
            System.out.println("Database mode: " + com.mivorashop.config.HibernateConfig.getActiveMode());
            boolean running = true;
            while (running) {
                printMenu();
                int choice = readInt("Choose an option");
                try {
                    switch (choice) {
                        case 1 -> registerCustomer();
                        case 2 -> viewAllCustomers();
                        case 3 -> searchCustomerById();
                        case 4 -> updateCustomer();
                        case 5 -> deleteCustomer();
                        case 6 -> addProduct();
                        case 7 -> viewAllProducts();
                        case 8 -> searchProduct();
                        case 9 -> updateProduct();
                        case 10 -> deleteProduct();
                        case 11 -> searchProductsByCategory();
                        case 12 -> searchProductsByPriceRange();
                        case 13 -> addProductTags();
                        case 14 -> placeCustomerOrder();
                        case 15 -> viewCustomerOrders();
                        case 16 -> viewOrderDetails();
                        case 17 -> updateOrderStatus();
                        case 18 -> viewProductStock();
                        case 19 -> runHqlDemonstrations();
                        case 20 -> running = false;
                        default -> System.out.println("Invalid menu option.");
                    }
                } catch (RuntimeException ex) {
                    System.out.println("Operation failed: " + ex.getMessage());
                }
            }
        } catch (RuntimeException ex) {
            System.err.println("Could not start Mivorashop.");
            System.err.println(ex.getMessage());
        } finally {
            HibernateUtil.shutdown();
            scanner.close();
            System.out.println("Application closed.");
        }
    }

    private static void printMenu() {
        System.out.println("\n================================================");
        System.out.println("1. Customer Registration");
        System.out.println("2. View All Customers");
        System.out.println("3. Search Customer by ID");
        System.out.println("4. Update Customer Details");
        System.out.println("5. Delete Customer");
        System.out.println("6. Add Product");
        System.out.println("7. View All Products");
        System.out.println("8. Search Product");
        System.out.println("9. Update Product");
        System.out.println("10. Delete Product");
        System.out.println("11. Search Products by Category");
        System.out.println("12. Search Products by Price Range");
        System.out.println("13. Add Product Tags");
        System.out.println("14. Place Customer Order");
        System.out.println("15. View Customer Orders");
        System.out.println("16. View Order Details");
        System.out.println("17. Update Order Status");
        System.out.println("18. View Product Stock");
        System.out.println("19. Hibernate HQL Demonstrations");
        System.out.println("20. Exit");
        System.out.println("================================================");
    }

    private static void registerCustomer() {
        String name = readRequired("Full Name");
        String email = readEmail();
        String phone = readRequired("Phone Number");
        String address = readRequired("Address");
        String city = readRequired("City");
        String state = readRequired("State");
        String postalCode = readRequired("Postal Code");
        UserRole role = readRole("Role (CUSTOMER/SELLER/ADMIN)");
        String password = readRequired("Password (minimum 6 characters)");
        if (password.length() < 6) throw new IllegalArgumentException("Password must be at least 6 characters");
        String confirmation = readRequired("Confirm Password");

        User saved = userService.registerUser(name, email, password, confirmation, role,
                new UserProfile(phone, address, city, state, postalCode, "Customer profile"));
        User reloaded = userService.getUserWithProfile(saved.getId());
        System.out.println("Customer saved successfully. Generated ID: " + reloaded.getId());
        printCustomer(reloaded);
    }

    private static void viewAllCustomers() {
        List<User> users = userService.listAllUsers();
        if (users.isEmpty()) {
            System.out.println("No customers found.");
            return;
        }
        users.forEach(MivorashopApplication::printCustomer);
    }

    private static void searchCustomerById() {
        Long id = readPositiveLong("Customer ID");
        User user = userService.getUserWithProfile(id);
        if (user == null) throw new IllegalArgumentException("Customer not found: ID " + id);
        printCustomer(user);
    }

    private static void updateCustomer() {
        Long id = readPositiveLong("Customer ID");
        User current = userService.getUserWithProfile(id);
        if (current == null) throw new IllegalArgumentException("Customer not found: ID " + id);
        UserProfile profile = current.getProfile();
        String name = readRequired("New Full Name", current.getName());
        String email = readRequired("New Email", current.getEmail());
        if (!email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"))
            throw new IllegalArgumentException("Invalid email format");
        UserRole role = readRole("New Role", current.getRole());
        String phone = readRequired("New Phone", profile == null ? "" : profile.getPhone());
        String address = readRequired("New Address", profile == null ? "" : profile.getAddress());
        String city = readRequired("New City", profile == null ? "" : profile.getCity());
        String state = readRequired("New State", profile == null ? "" : profile.getState());
        String postal = readRequired("New Postal Code", profile == null ? "" : profile.getPincode());
        User updated = userService.updateUser(id, name, email, role, phone, address, city, state, postal);
        if (updated == null) throw new IllegalArgumentException("Customer not found: ID " + id);
        System.out.println("Customer updated.");
        printCustomer(userService.getUserWithProfile(id));
    }

    private static void deleteCustomer() {
        Long id = readPositiveLong("Customer ID");
        if (!readYesNo("Delete customer " + id + "?")) return;
        if (!userService.deleteUser(id)) throw new IllegalArgumentException("Customer not found: ID " + id);
        System.out.println("Customer deleted.");
    }

    private static void addProduct() {
        String sku = readRequired("SKU").trim();
        if (productDAO.findBySku(sku) != null)
            throw new IllegalStateException("Duplicate SKU: " + sku);
        String name = readRequired("Product Name");
        String description = readRequired("Description");
        BigDecimal price = readNonNegativeDecimal("Price");
        int stock = readNonNegativeInt("Stock Quantity");
        Category category = selectOrCreateCategory();
        Long sellerId = readPositiveLong("Seller ID");
        User seller = userService.getUserWithProfile(sellerId);
        if (seller == null) throw new IllegalArgumentException("Seller not found: ID " + sellerId);
        boolean active = readYesNo("Is product active?");
        List<Long> tagIds = selectTagIds(false);
        Product product = catalogService.createProduct(sku, name, description, price, stock,
                category, seller, tagIds);
        product = catalogService.updateProduct(product.getId(), name, description, price, stock,
                category, seller, active, tagIds);
        System.out.println("Product saved successfully. Generated ID: " + product.getId());
        printProduct(product);
    }

    private static void viewAllProducts() {
        List<Product> products = productDAO.findAll();
        if (products.isEmpty()) {
            System.out.println("No products found.");
            return;
        }
        products.forEach(MivorashopApplication::printProduct);
    }

    private static void searchProduct() {
        Long id = readPositiveLong("Product ID");
        Product product = catalogService.getProductWithAssociations(id);
        if (product == null) throw new IllegalArgumentException("Product not found: ID " + id);
        printProduct(product);
    }

    private static void updateProduct() {
        Long id = readPositiveLong("Product ID");
        Product current = catalogService.getProductWithAssociations(id);
        if (current == null) throw new IllegalArgumentException("Product not found: ID " + id);
        String name = readRequired("New Product Name", current.getProductName());
        String description = readRequired("New Description", current.getDescription());
        BigDecimal price = readNonNegativeDecimal("New Price", current.getPrice());
        int stock = readNonNegativeInt("New Stock", current.getStock());
        boolean active = readYesNo("Active status?", current.isActive());
        Category category = selectOrCreateCategory();
        Long sellerId = readPositiveLong("Seller ID", current.getSeller().getId());
        User seller = userService.getUserWithProfile(sellerId);
        if (seller == null) throw new IllegalArgumentException("Seller not found: ID " + sellerId);
        List<Long> tagIds = selectTagIds(true);
        Product updated = catalogService.updateProduct(id, name, description, price, stock,
                category, seller, active, tagIds.isEmpty() ? null : tagIds);
        System.out.println("Product updated.");
        printProduct(catalogService.getProductWithAssociations(updated.getId()));
    }

    private static void deleteProduct() {
        Long id = readPositiveLong("Product ID");
        if (!readYesNo("Delete product " + id + "?")) return;
        if (!catalogService.deleteProduct(id)) throw new IllegalArgumentException("Product not found: ID " + id);
        System.out.println("Product deleted.");
    }

    private static void searchProductsByCategory() {
        String categoryName = readRequired("Category name");
        List<Product> products = catalogService.findByCategory(categoryName);
        printProducts(products);
    }

    private static void searchProductsByPriceRange() {
        BigDecimal min = readNonNegativeDecimal("Minimum price");
        BigDecimal max = readNonNegativeDecimal("Maximum price");
        if (max.compareTo(min) < 0) throw new IllegalArgumentException("Maximum price cannot be below minimum");
        printProducts(catalogService.findInPriceRange(min, max));
    }

    private static void addProductTags() {
        Long productId = readPositiveLong("Product ID");
        Product product = catalogService.getProductWithAssociations(productId);
        if (product == null) throw new IllegalArgumentException("Product not found: ID " + productId);
        List<Long> tagIds = selectTagIds(false);
        if (tagIds.isEmpty()) throw new IllegalArgumentException("No tags selected");
        Product updated = catalogService.addProductTags(productId, tagIds);
        printProduct(catalogService.getProductWithAssociations(updated.getId()));
    }

    private static void placeCustomerOrder() {
        Long customerId = readPositiveLong("Customer ID");
        if (userService.getUserWithProfile(customerId) == null)
            throw new IllegalArgumentException("Customer not found: ID " + customerId);
        viewAllProducts();
        Map<Long, Integer> quantities = new LinkedHashMap<>();
        while (true) {
            Long productId = readPositiveLong("Product ID (0 to finish)");
            if (productId == 0) break;
            Product product = catalogService.getProductWithAssociations(productId);
            if (product == null) throw new IllegalArgumentException("Product not found: ID " + productId);
            int quantity = readPositiveInt("Quantity");
            if (quantity > product.getStock())
                throw new IllegalStateException("Insufficient stock. Available: " + product.getStock());
            quantities.merge(productId, quantity, Integer::sum);
            if (!readYesNo("Add another product?")) break;
        }
        if (quantities.isEmpty()) throw new IllegalArgumentException("Order must contain at least one product");
        if (!readYesNo("Confirm and place order?")) {
            System.out.println("Order cancelled.");
            return;
        }
        String orderNumber = "ORD-" + System.currentTimeMillis();
        Order order = orderService.placeOrder(orderNumber, customerId, quantities);
        Order reloaded = orderDAO.findById(order.getId());
        System.out.println("Order placed successfully. Generated ID: " + reloaded.getId());
        printOrder(reloaded);
    }

    private static void viewCustomerOrders() {
        Long customerId = readPositiveLong("Customer ID");
        List<Order> orders = orderService.getCustomerOrders(customerId);
        if (orders.isEmpty()) {
            System.out.println("No orders found.");
            return;
        }
        for (Order order : orders) {
            printOrder(order);
        }
    }

    private static void viewOrderDetails() {
        Long orderId = readPositiveLong("Order ID");
        Order order = orderService.getOrderDetails(orderId);
        if (order == null) throw new IllegalArgumentException("Order not found: ID " + orderId);
        printOrder(order);
    }

    private static void updateOrderStatus() {
        Long orderId = readPositiveLong("Order ID");
        OrderStatus status = readOrderStatus();
        if (!orderService.updateOrderStatus(orderId, status))
            throw new IllegalArgumentException("Order not found: ID " + orderId);
        System.out.println("Order status updated.");
        printOrder(orderService.getOrderDetails(orderId));
    }

    private static void viewProductStock() {
        Long id = readPositiveLong("Product ID");
        Product product = catalogService.getProductWithAssociations(id);
        if (product == null) throw new IllegalArgumentException("Product not found: ID " + id);
        System.out.println(product.getProductName() + " (SKU " + product.getSku()
                + ") stock: " + product.getStock());
    }

    private static void runHqlDemonstrations() {
        System.out.println("HQL demonstrations use records currently in the database:");
        Object[] summary = reportDAO.getInventorySummary();
        if (summary != null) {
            System.out.printf("Inventory: count=%s, stock=%s, avg price=%s, min=%s, max=%s%n",
                    summary[0], summary[1], summary[2], summary[3], summary[4]);
        }
        List<CategoryStatsDTO> stats = reportDAO.getCategoryStatsHavingMinProducts(1L);
        stats.forEach(s -> System.out.println("Category statistics: " + s));
        reportDAO.findProductsWithTagsInnerJoin().forEach(r ->
                System.out.println("Inner JOIN: " + r[0] + " | " + r[1] + " | " + r[2]));
        reportDAO.findAllCategoriesWithProductCountsLeftJoin().forEach(r ->
                System.out.println("Left JOIN: " + r[0] + " | product count=" + r[1]));
        reportDAO.findCustomerSpendingSummary().forEach(r ->
                System.out.println("Customer spending: " + r[0] + " | " + r[1] + " | " + r[2] + " | " + r[3]));
        reportDAO.findTopProductsNativeSql(5).forEach(r ->
                System.out.println("Native SQL top product: " + r[0] + " | " + r[1] + " | stock=" + r[2]));
        printProducts(productDAO.findPaginated(1, 5));
    }

    private static Category selectOrCreateCategory() {
        List<Category> categories = categoryDAO.findAll();
        if (!categories.isEmpty()) {
            System.out.println("Available categories:");
            categories.forEach(c -> System.out.println(c.getId() + " - " + c.getName()));
        }
        String name = readRequired("Category name");
        Category category = categoryDAO.findByName(name);
        if (category == null) {
            String description = readRequired("Category description");
            category = catalogService.createCategory(name, description);
        }
        return category;
    }

    private static List<Long> selectTagIds(boolean allowEmpty) {
        List<Tag> tags = tagDAO.findAll();
        if (!tags.isEmpty()) {
            System.out.println("Available tags:");
            tags.forEach(t -> System.out.println(t.getId() + " - " + t.getName()));
        }
        String input = readLine("Tag IDs separated by commas" + (allowEmpty ? " (blank to keep/clear?)" : ""));
        List<Long> ids = new ArrayList<>();
        if (input.isBlank()) return ids;
        for (String part : input.split(",")) {
            try {
                Long id = Long.parseLong(part.trim());
                if (tagDAO.findById(id) != null) ids.add(id);
                else System.out.println("Ignoring unknown tag ID: " + id);
            } catch (NumberFormatException ex) {
                System.out.println("Ignoring invalid tag ID: " + part);
            }
        }
        if (!allowEmpty && ids.isEmpty()) {
            String newTag = readLine("Create a new tag? Enter name or blank to skip");
            if (!newTag.isBlank()) ids.add(catalogService.createTag(newTag).getId());
        }
        return ids;
    }

    private static void printCustomer(User user) {
        System.out.println("Customer ID=" + user.getId() + ", Name=" + user.getName()
                + ", Email=" + user.getEmail() + ", Role=" + user.getRole());
        if (user.getProfile() != null) {
            UserProfile p = user.getProfile();
            System.out.println("  Profile: Phone=" + p.getPhone() + ", Address=" + p.getAddress()
                    + ", City=" + p.getCity() + ", State=" + p.getState()
                    + ", PostalCode=" + p.getPincode());
        }
    }

    private static void printProduct(Product product) {
        System.out.println(product);
        if (product.getCategory() != null)
            System.out.println("  Category=" + product.getCategory().getName());
        if (product.getSeller() != null)
            System.out.println("  Seller=" + product.getSeller().getName() + " (ID " + product.getSeller().getId() + ")");
        if (product.getTags() != null && !product.getTags().isEmpty())
            System.out.println("  Tags=" + product.getTags());
    }

    private static void printProducts(List<Product> products) {
        if (products.isEmpty()) {
            System.out.println("No matching products found.");
            return;
        }
        products.forEach(MivorashopApplication::printProduct);
    }

    private static void printOrder(Order order) {
        if (order == null) return;
        System.out.println("Order ID=" + order.getId() + ", Number=" + order.getOrderNumber()
                + ", Status=" + order.getStatus() + ", Total=" + order.getTotalAmount());
        if (order.getCustomer() != null)
            System.out.println("  Customer=" + order.getCustomer().getName()
                    + " (ID " + order.getCustomer().getId() + ")");
        for (OrderItem item : order.getItems()) {
            System.out.println("  " + item);
        }
    }

    private static String readLine(String prompt) {
        System.out.print(prompt + ": ");
        return scanner.nextLine().trim();
    }

    private static String readRequired(String prompt) {
        while (true) {
            String value = readLine(prompt);
            if (!value.isBlank()) return value;
            System.out.println("This field cannot be empty.");
        }
    }

    private static String readRequired(String prompt, String defaultValue) {
        System.out.print(prompt + " [" + defaultValue + "]: ");
        String value = scanner.nextLine().trim();
        return value.isBlank() ? defaultValue : value;
    }

    private static String readEmail() {
        while (true) {
            String email = readRequired("Email");
            if (email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) return email;
            System.out.println("Invalid email format.");
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readLine(prompt));
            } catch (NumberFormatException ex) {
                System.out.println("Enter a valid integer.");
            }
        }
    }

    private static int readNonNegativeInt(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value >= 0) return value;
            System.out.println("Value cannot be negative.");
        }
    }

    private static int readNonNegativeInt(String prompt, int defaultValue) {
        while (true) {
            String value = readLine(prompt + " [" + defaultValue + "]");
            if (value.isBlank()) return defaultValue;
            try {
                int parsed = Integer.parseInt(value);
                if (parsed >= 0) return parsed;
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Enter a valid non-negative integer.");
        }
    }

    private static int readPositiveInt(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value > 0) return value;
            System.out.println("Value must be greater than zero.");
        }
    }

    private static Long readPositiveLong(String prompt) {
        while (true) {
            try {
                long value = Long.parseLong(readLine(prompt));
                if (value >= 0) return value;
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Enter a valid non-negative ID.");
        }
    }

    private static Long readPositiveLong(String prompt, Long defaultValue) {
        String value = readLine(prompt + " [" + defaultValue + "]");
        if (value.isBlank()) return defaultValue;
        try {
            long parsed = Long.parseLong(value);
            if (parsed > 0) return parsed;
        } catch (NumberFormatException ignored) {
        }
        throw new IllegalArgumentException("Enter a valid positive ID");
    }

    private static BigDecimal readNonNegativeDecimal(String prompt) {
        while (true) {
            try {
                BigDecimal value = new BigDecimal(readLine(prompt));
                if (value.compareTo(BigDecimal.ZERO) >= 0) return value.setScale(2);
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Enter a valid non-negative number.");
        }
    }

    private static BigDecimal readNonNegativeDecimal(String prompt, BigDecimal defaultValue) {
        String value = readLine(prompt + " [" + defaultValue + "]");
        if (value.isBlank()) return defaultValue;
        try {
            BigDecimal parsed = new BigDecimal(value);
            if (parsed.compareTo(BigDecimal.ZERO) >= 0) return parsed.setScale(2);
        } catch (NumberFormatException ignored) {
        }
        throw new IllegalArgumentException("Enter a valid non-negative price");
    }

    private static boolean readYesNo(String prompt) {
        while (true) {
            String value = readLine(prompt + " (yes/no)").toLowerCase();
            if (value.equals("yes") || value.equals("y")) return true;
            if (value.equals("no") || value.equals("n")) return false;
            System.out.println("Enter yes or no.");
        }
    }

    private static boolean readYesNo(String prompt, boolean defaultValue) {
        String value = readLine(prompt + " (yes/no) [" + (defaultValue ? "yes" : "no") + "]");
        if (value.isBlank()) return defaultValue;
        if (value.equalsIgnoreCase("yes") || value.equalsIgnoreCase("y")) return true;
        if (value.equalsIgnoreCase("no") || value.equalsIgnoreCase("n")) return false;
        throw new IllegalArgumentException("Enter yes or no");
    }

    private static UserRole readRole(String prompt) {
        while (true) {
            try {
                return UserRole.valueOf(readRequired(prompt).toUpperCase());
            } catch (IllegalArgumentException ex) {
                System.out.println("Enter CUSTOMER, SELLER, or ADMIN.");
            }
        }
    }

    private static UserRole readRole(String prompt, UserRole defaultValue) {
        String value = readLine(prompt + " [" + defaultValue + "]");
        if (value.isBlank()) return defaultValue;
        try {
            return UserRole.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Enter CUSTOMER, SELLER, or ADMIN");
        }
    }

    private static OrderStatus readOrderStatus() {
        while (true) {
            try {
                return OrderStatus.valueOf(readRequired("Status (PENDING/CONFIRMED/SHIPPED/DELIVERED/CANCELLED)").toUpperCase());
            } catch (IllegalArgumentException ex) {
                System.out.println("Invalid order status.");
            }
        }
    }
}

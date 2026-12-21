package com.temasekpizzas;

import com.temasekpizzas.model.*;
import com.temasekpizzas.repository.UserRepository;
import com.temasekpizzas.security.PasswordHasher;
import com.temasekpizzas.service.AuthenticationService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== CATEGORY AND PRODUCT TESTS ===");
        testCategoryAndProduct();

        System.out.println("\n=== MENU TESTS ===");
        testMenu();

        System.out.println("\n=== CART TESTS ===");
        testCart();

        System.out.println("\n=== USER TESTS ===");
        testUsers();

        System.out.println("\n=== USER REPOSITORY TESTS ===");
        testUserRepository();

        System.out.println("\n=== PASSWORD HASHER TESTS ===");
        testPasswordHasher();

        System.out.println("\n=== AUTHENTICATION SERVICE TESTS ===");
        testAuthenticationService();

        System.out.println("\n=== REPOSITORY DEPENDENCY INJECTION TESTS ===");
        testRepositoryDependencyInjection();
    }

    private static void check(boolean condition, String description) {
        if(!condition) {
            throw new AssertionError(description);
        }
        System.out.println("PASS: " + description);
    }

    private static void expectIllegalArgument(Runnable action, String description) {
        try {
            action.run();
        } catch(IllegalArgumentException e) {
            System.out.println("PASS: " + description + " (" + e.getMessage() + ")");
            return;
        }
        throw new AssertionError("Expected Exception: " + description);
    }

    private static void testCategoryAndProduct() {
        // Create Categories
        Category mains = new Category(1, "Mains");
        Category pizza = new Category(2, "Pizza", mains);

        // Create a Product
        Product hawaiianPizza = new Product(
                1,
                "Hawaiian Pizza",
                "Ham, Pineapple and Mozzarella Cheese",
                new BigDecimal("12.90"),
                null,
                pizza);

        // Test Product Attributes
        System.out.println("ID: " + hawaiianPizza.getId());
        System.out.println("Name: " + hawaiianPizza.getName());
        System.out.println("Description: " + hawaiianPizza.getDescription());
        System.out.println("Base Price: $" + hawaiianPizza.getBasePrice());
        System.out.println("Category: " + hawaiianPizza.getCategory().getName());

        // Test Category Hierarchy
        System.out.println("Parent Category: " + hawaiianPizza.getCategory().getParent().getName());

        // Test Price Modification
        hawaiianPizza.setBasePrice(new BigDecimal("14.90"));
        System.out.println("Updated Price: $" + hawaiianPizza.getBasePrice());

        // Test Invalid Price
        try {
            hawaiianPizza.setBasePrice(new BigDecimal("-5.00"));
        } catch (IllegalArgumentException e) {
            System.out.println("Validation: " + e.getMessage());
        }

        // Verify Invalid Price did NOT modify the Product
        System.out.println("Current Price: $" + hawaiianPizza.getBasePrice());

        System.out.println("All Category and Product Tests Passed!");
    }

    private static void testMenu() {
        Category mains = new Category(1, "Mains");
        Category pizza = new Category(2, "Pizza", mains);
        Category pasta = new Category(3, "Pasta", mains);
        Category vegetarianPizza = new Category(4, "Vegetarian Pizza", pizza);
        Category desserts = new Category(5, "Desserts");

        Product margherita = new Product(
                1, "Margherita Pizza", "Tomato and Mozzarella",
                new BigDecimal("12.90"), null, vegetarianPizza);

        Product carbonara = new Product(
                2, "Carbonara", "Creamy Pasta",
                new BigDecimal("13.90"), null, pasta);

        Product chocolateLavaCake = new Product(
                3, "Chocolate Lava Cake", "Warm Chocolate Cake",
                new BigDecimal("6.90"), null, desserts);

        Menu menu = new Menu();

        menu.addProduct(margherita);
        menu.addProduct(carbonara);
        menu.addProduct(chocolateLavaCake);

        // Test Retrieval
        check(menu.getAllProducts().size() == 3, "Add Products");
        check(menu.getProductById(1) == margherita, "Find Product by ID");
        check(menu.getProductById(99) == null, "Unknown Product ID");
        expectIllegalArgument(() -> menu.getProductsByCategory(null), "Reject Null Category");

        // Test Recursive Category Filtering
        check(menu.getProductsByCategory(mains).size() == 2, "Filter by Mains");
        check(menu.getProductsByCategory(pizza).size() == 1, "Filter by Pizza");
        check(menu.getProductsByCategory(desserts).size() == 1, "Filter by Desserts");
        check(vegetarianPizza.getRootCategory() == mains, "Find Root Category");

        // Test Searching
        check(menu.searchProducts("PIZZA").size() == 1, "Case-Insensitive Search");
        check(menu.searchProducts("Burger").isEmpty(), "No Search Results");
        expectIllegalArgument(() -> menu.searchProducts(null), "Reject Null Search Text");

        // Test Validation
        expectIllegalArgument(() -> menu.addProduct(margherita), "Duplicate ID");
        expectIllegalArgument(() -> menu.addProduct(null), "Null Product");
        expectIllegalArgument(() -> mains.setParent(vegetarianPizza), "Prevent Category Cycle");
        check(mains.getParent() == null, "Preserve Hierarchy After Invalid Parent Assignment");

        // Test Editing
        menu.editProduct(
                1, "Premium Margherita Pizza", "Extra Cheese",
                new BigDecimal("15.90"), null, vegetarianPizza);

        check(margherita.getName().equals("Premium Margherita Pizza")
                        && margherita.getBasePrice().equals(new BigDecimal("15.90")),
                "Edit Product");

        expectIllegalArgument(() -> menu.editProduct(
                        1, "Invalid", "Invalid",
                        new BigDecimal("-1.00"), null, vegetarianPizza),
                "Reject Invalid Edit");

        check(margherita.getName().equals("Premium Margherita Pizza")
                        && margherita.getBasePrice().equals(new BigDecimal("15.90")),
                "Preserve Product After Invalid Edit");

        expectIllegalArgument(() -> menu.editProduct(
                99, "Invalid", "Invalid",
                new BigDecimal("15.90"), null, null),
                "Reject Edit of Non-Existent Product");

        check(menu.getProductById(99) == null, "Preserve After Invalid Edit");

        // Test Incomplete Product
        Product incomplete = new Product(
                4, null, "", new BigDecimal("1.00"),
                null, null);

        menu.addProduct(incomplete);

        check(menu.getProductsByCategory(mains).size() == 2, "Skip Null Category");
        check(menu.searchProducts("PIZZA").size() == 1, "Skip Null Name");

        menu.removeProduct(4);

        // Test Deletion
        menu.removeProduct(2);
        check(menu.getProductById(2) == null
                && menu.getAllProducts().size() == 2, "Remove Product");

        System.out.println("All Menu Tests Passed!");
    }

    private static void testCart() {
        // Create Categories
        Category pizza = new Category(1, "Pizza");
        Category desserts = new Category(2, "Desserts");

        // Create Products
        Product margherita = new Product(
                1, "Margherita Pizza", "Tomato and Mozzarella",
                new BigDecimal("12.90"), null, pizza);

        Product chocolateLavaCake = new Product(
                2, "Chocolate Lava Cake", "Warm Chocolate Cake",
                new BigDecimal("6.90"), null, desserts);

        // Create CartItems
        CartItem item1 = new CartItem(1, margherita, 2);
        CartItem item2 = new CartItem(2, chocolateLavaCake, 3);

        // Test CartItem Attributes
        check(item1.getId() == 1, "CartItem ID");
        check(item1.getProduct() == margherita, "CartItem Product");
        check(item1.getQuantity() == 2, "CartItem Quantity");

        // Test Subtotal
        check(item1.getSubtotal().compareTo(
                new BigDecimal("25.80")) == 0, "CartItem Subtotal");

        // Test CartItem Validation
        expectIllegalArgument(
                () -> new CartItem(0, margherita, 2),
                "Reject Invalid CartItem ID");

        expectIllegalArgument(
                () -> new CartItem(3, null, 2),
                "Reject Null Product");

        expectIllegalArgument(
                () -> new CartItem(3, margherita, 0),
                "Reject Zero Quantity");

        expectIllegalArgument(
                () -> new CartItem(3, margherita, -1),
                "Reject Negative Quantity");

        // Create New Cart
        Cart cart = new Cart(1);

        check(cart.isCartEmpty(), "Cart Initially Empty");
        check(cart.getTotalQuantity() == 0, "Initial Total Quantity");
        check(cart.getCartTotal().compareTo(BigDecimal.ZERO) == 0,
                "Cart Total Initially $0");

        // Test Adding CartItems to Cart
        cart.addCartItem(item1);
        cart.addCartItem(item2);

        check(!cart.isCartEmpty(), "Cart Is Not Empty");
        check(cart.getAllCartItems().size() == 2, "Add CartItems");
        check(cart.getTotalQuantity() == 5, "Total Quantity");
        check(cart.getCartTotal().compareTo(
                new BigDecimal("46.50")) == 0, "Cart Total");

        // Test Retrieval
        check(cart.getCartItemById(1) == item1, "Find CartItem by ID");
        check(cart.getCartItemById(99) == null, "Unknown CartItem ID");

        // Test Cart Validation
        expectIllegalArgument(() -> new Cart(0), "Reject Invalid Cart ID");
        expectIllegalArgument(() -> cart.addCartItem(null), "Reject Null CartItem");

        expectIllegalArgument(
                () -> cart.addCartItem(new CartItem(1, margherita, 1)),
                "Reject Duplicate CartItem ID");

        check(cart.getAllCartItems().size() == 2,
                "Preserve Cart After Invalid Addition");

        // Test Quantity Update
        cart.updateQuantity(1, 1);
        check(item1.getQuantity() == 1, "Update Quantity");
        check(cart.getTotalQuantity() == 4, "Updated Total Quantity");

        check(cart.getCartTotal().compareTo(
                new BigDecimal("33.60")) == 0, "Updated Cart Total");

        // Test Invalid Quantity Update
        expectIllegalArgument(
                () -> cart.updateQuantity(1, -1),
                "Reject Negative Quantity Update");

        check(item1.getQuantity() == 1,
                "Preserve Quantity After Invalid Update");

        expectIllegalArgument(
                () -> cart.updateQuantity(99, 2),
                "Reject Update of Non-Existent CartItem");

        // Test Automatic Removal at Zero Quantity
        cart.updateQuantity(1, 0);

        check(cart.getCartItemById(1) == null,
                "Remove CartItem When Quantity Reaches Zero");

        check(cart.getCartTotal().compareTo(
                new BigDecimal("20.70")) == 0, "Total After Removal");

        // Test Explicit Removal
        cart.removeCartItem(2);
        check(cart.isCartEmpty(), "Remove Remaining CartItem");
        check(cart.getCartTotal().compareTo(BigDecimal.ZERO) == 0,
                "Total After Removing All Items");

        // Test Emptying Cart
        cart.addCartItem(item1);
        cart.addCartItem(item2);
        cart.emptyCart();

        check(cart.isCartEmpty(), "Empty Cart");
        check(cart.getTotalQuantity() == 0, "Quantity After Emptying Cart");
        check(cart.getCartTotal().compareTo(BigDecimal.ZERO) == 0,
                "Total After Emptying Cart");

        System.out.println("All Cart Tests Passed!");
    }

    private static void testUsers() {
        // Create Users
        Customer customer = new Customer(1, "Tony Stark", "tonystark@gmail.com",
                "test-hash-1", "90008000");

        Staff staff = new Staff(2, "Bruce Banner", "brucebanner@gmail.com",
                "test-hash-2", "80009000");

        // Test Inherited Attributes
        check(customer.getId() == 1, "Customer ID");
        check(customer.getName().equals("Tony Stark"), "Customer Name");
        check(customer.getEmail().equals("tonystark@gmail.com"), "Customer Email");
        check(customer.getPasswordHash().equals("test-hash-1"), "Customer Password Hash");
        check(customer.getPhoneNumber().equals("90008000"), "Customer Phone Number");

        check(staff.getId() == 2, "Staff ID");
        check(staff.getName().equals("Bruce Banner"), "Staff Name");
        check(staff.getEmail().equals("brucebanner@gmail.com"), "Staff Email");
        check(staff.getPasswordHash().equals("test-hash-2"), "Staff Password Hash");
        check(staff.getPhoneNumber().equals("80009000"), "Staff Phone Number");

        // Test Roles
        check(customer.getRole() == Role.CUSTOMER, "Customer Role");
        check(staff.getRole() == Role.STAFF, "Staff Role");

        // Test Subclass Attributes (Customer)
        check(customer.getAddress() == null, "Customer Initially Has No Address");
        check(customer.getPostalCode() == null, "Customer Initially Has No Postal Code");
        check(customer.getCart() != null, "Customer Cart Initialised");
        check(customer.getCart().getId() == customer.getId(), "Customer Cart ID");
        check(customer.getCart().isCartEmpty(), "Customer Cart Initially Empty");

        customer.setAddress("50 Nanyang Avenue");
        customer.setPostalCode("639798");
        check(customer.getAddress().equals("50 Nanyang Avenue"), "Update Address");
        check(customer.getPostalCode().equals("639798"), "Update Postal Code");

        // Test Input Validation
        expectIllegalArgument(
                () -> new Customer(-1, "Tony Stark", "tonystark@gmail.com",
                        "test-hash-1", "90008000"),
                "Reject Invalid Customer ID");

        expectIllegalArgument(
                () -> new Staff(-1, "Bruce Banner", "brucebanner@gmail.com",
                        "test-hash-2", "80009000"),
                "Reject Invalid Staff ID");

        expectIllegalArgument(
                () -> customer.setName(null),
                "Reject Null Name");

        expectIllegalArgument(
                () -> customer.setName("   "),
                "Reject Blank Name");

        expectIllegalArgument(
                () -> customer.setEmail("tonystarkgmail.com"),
                "Reject Invalid Email");

        expectIllegalArgument(
                () -> customer.setEmail(null),
                "Reject Null Email");

        expectIllegalArgument(
                () -> customer.setPhoneNumber("900080007000"),
                "Reject Invalid Phone Number");

        expectIllegalArgument(
                () -> customer.setPhoneNumber(null),
                "Reject Null Phone Number");

        expectIllegalArgument(
                () -> customer.setPasswordHash("       "),
                "Reject Invalid Password Hash");

        expectIllegalArgument(
                () -> customer.setPasswordHash(null),
                "Reject Null Password Hash");

        expectIllegalArgument(
                () -> customer.setAddress("   "),
                "Reject Blank Address");

        expectIllegalArgument(
                () -> customer.setPostalCode("12345"),
                "Reject Invalid Postal Code");

        // Preserve State After Invalid Updates
        check(customer.getName().equals("Tony Stark"),
                "Preserve Name After Invalid Update");

        check(customer.getEmail().equals("tonystark@gmail.com"),
                "Preserve Email After Invalid Update");

        check(customer.getPhoneNumber().equals("90008000"),
                "Preserve Phone Number After Invalid Update");

        check(customer.getPasswordHash().equals("test-hash-1"),
                "Preserve Password Hash After Invalid Update");

        check(customer.getAddress().equals("50 Nanyang Avenue"),
                "Preserve Address After Invalid Update");

        check(customer.getPostalCode().equals("639798"),
                "Preserve Postal Code After Invalid Update");

        // Test Removal of Optional Attributes
        customer.setAddress(null);
        customer.setPostalCode(null);

        check(customer.getAddress() == null, "Remove Saved Address");
        check(customer.getPostalCode() == null, "Remove Saved Postal Code");

        // Test Runtime Polymorphism
        List<User> users = new ArrayList<>();
        users.add(customer);
        users.add(staff);

        check(users.get(0).getRole() == Role.CUSTOMER,
                "Polymorphic Customer Role");

        check(users.get(1).getRole() == Role.STAFF,
                "Polymorphic Staff Role");

        // Test Seven-Parameter Customer Constructor
        Customer anotherCustomer = new Customer(
                3, "Peter Parker", "peterparker@gmail.com",
                "test-hash-3", "91112222",
                "50 Nanyang Avenue", "639798");

        check(anotherCustomer.getAddress().equals("50 Nanyang Avenue"),
                "Initialise Customer Address");

        check(anotherCustomer.getPostalCode().equals("639798"),
                "Initialise Customer Postal Code");

        System.out.println("All User Tests Passed!");
    }

    private static void testUserRepository() {
        // Create Users
        Customer customer = new Customer(1, "Tony Stark", "tonystark@gmail.com",
                "test-hash-1", "90008000");

        Staff staff = new Staff(2, "Bruce Banner", "brucebanner@gmail.com",
                "test-hash-2", "80009000");

        UserRepository userRepository = new UserRepository();

        check(userRepository.getAllUsers().isEmpty(), "User Repository Initially Empty");

        // Test Insertion
        userRepository.addUser(customer);
        userRepository.addUser(staff);
        check(userRepository.getAllUsers().size() == 2, "Add Users");

        // Test Retrieval
        check(userRepository.getUserById(1) == customer,
                "Find Customer by ID");
        check(userRepository.getUserByEmail("tonystark@gmail.com") == customer,
                "Find Customer by Email");

        check(userRepository.getUserById(2) == staff,
                "Find Staff by ID");
        check(userRepository.getUserByEmail("bruceBaNner@gmail.com") == staff,
                "Find Staff by Email");

        check(userRepository.getUserById(99) == null,
                "Unknown User ID");
        check(userRepository.getUserByEmail("steverogers@gmail.com") == null,
                "Unknown User Email");

        // Test Input Validation
        expectIllegalArgument(
                () -> userRepository.addUser(null),
                "Reject Null User");

        expectIllegalArgument(
                () -> userRepository.getUserByEmail(null),
                "Reject Null Email");

        expectIllegalArgument(
                () -> userRepository.getUserByEmail("    "),
                "Reject Blank Email");

        // Test Duplicate IDs
        Customer duplicateId = new Customer(
                1, "Steve Rogers", "steverogers@gmail.com",
                "test-hash-3", "91112222");

        expectIllegalArgument(
                () -> userRepository.addUser(duplicateId),
                "Reject Duplicate User ID");

        // Test Duplicate Emails
        Customer duplicateEmail = new Customer(
                3, "Steve Rogers", "tonystark@gmail.com",
                "test-hash-3", "91112222");

        expectIllegalArgument(
                () -> userRepository.addUser(duplicateEmail),
                "Reject Duplicate User Email");

        Customer duplicateEmailDifferentCase = new Customer(
                4, "Steve Rogers", "TONYSTARK@gmail.com",
                "test-hash-4", "91112222");

        expectIllegalArgument(
                () -> userRepository.addUser(duplicateEmailDifferentCase),
                "Reject Case-Insensitive Duplicate Email");

        // Test State Preservation
        check(userRepository.getAllUsers().size() == 2,
                "Preserve Repository Size After Invalid Additions");
        check(userRepository.getUserById(1) == customer,
                "Preserve Original Customer");
        check(userRepository.getUserById(2) == staff,
                "Preserve Original Staff");

        System.out.println("User Repository Tests Passed!");
    }

    private static void testPasswordHasher() {
        String password = "Pizza123!";

        // Hash Twice to Check if Random Salting Works
        String hash1 = PasswordHasher.hashPassword(password); // Pizza123! + RandomSalt1 -> hash1
        String hash2 = PasswordHasher.hashPassword(password); // Pizza123! + RandomSalt2 -> hash2

        // Verify if a Hash was Generated
        check(hash1 != null && !hash1.isBlank(), "Generated Password Hash");

        // Verify that Password was not Returned Unchanged
        check(!hash1.equals(password), "Hash Differs From Plaintext");

        // Verify Correct and Incorrect Passwords
        check(PasswordHasher.verifyPassword(password, hash1), "Verify Correct Password");
        check(!PasswordHasher.verifyPassword("WrongPassword", hash1), "Reject Incorrect Password");

        // Verify Random Salting
        check(!hash1.equals(hash2), "Same Password Produces Different Hashes");

        // Verify Password Against Second Hash
        check(PasswordHasher.verifyPassword(password, hash2), "Verify Password Against Second Hash");

        // Test Input Validation
        expectIllegalArgument(() -> PasswordHasher.hashPassword(null),
                "Reject Null Password");
        expectIllegalArgument(() -> PasswordHasher.hashPassword("    "),
                "Reject Blank Password");

        check(!PasswordHasher.verifyPassword(null, hash1),
                "Reject Null Password Verification");
        check(!PasswordHasher.verifyPassword(password, null),
                "Reject Null Hash Verification");

        check(!PasswordHasher.verifyPassword("   ", hash1),
                "Reject Blank Password Verification");
        check(!PasswordHasher.verifyPassword(password, "   "),
                "Reject Blank Hash Verification");

        System.out.println("Password Hasher Tests Passed!");
    }

    private static void testAuthenticationService() {
        UserRepository repository = new UserRepository();
        AuthenticationService authService = new AuthenticationService(repository);

        String password = "PizzaLover3000!2026";
        String shortPassword = "a".repeat(14);
        String minimumPassword = "a".repeat(15);
        String maximumPassword = "a".repeat(128);
        String longPassword = "a".repeat(129);

        Customer customer = authService.registerCustomer(
                "Tony Stark",
                "tonystark@gmail.com",
                password,
                "90008000");

        // Test Registration
        check(customer.getId() == 1, "Automatically Generate User ID");
        check(repository.getUserById(1) == customer,
                "Store Registered Customer");
        check(!customer.getPasswordHash().equals(password),
                "Do Not Store Plaintext Password");

        // Test Login
        check(authService.login("tonystark@gmail.com", password) == customer,
                "Successful Customer Login");

        String staffPassword = "StaffPassword2026!";

        Staff staff = new Staff(
                100,
                "Bruce Banner",
                "brucebanner@gmail.com",
                PasswordHasher.hashPassword(staffPassword),
                "80009000");

        repository.addUser(staff);

        check(authService.login("brucebanner@gmail.com", staffPassword) == staff,
                "Successful Staff Login");

        // Test Password Length Boundaries and ID Generation
        Customer customer2 = authService.registerCustomer(
                "Steve Rogers",
                "steverogers@gmail.com",
                minimumPassword,
                "91112222");

        Customer customer3 = authService.registerCustomer(
                "Peter Parker",
                "peterparker@gmail.com",
                maximumPassword,
                "92223333");

        check(customer2.getId() == 101, "Generate ID After Existing Staff");
        check(customer3.getId() == 102, "Generate Next Sequential ID");

        check(authService.login(customer2.getEmail(), minimumPassword) == customer2,
                "Accept Minimum Password Length");
        check(authService.login(customer3.getEmail(), maximumPassword) == customer3,
                "Accept Maximum Password Length");

        // Test Invalid Password Lengths
        expectIllegalArgument(
                () -> authService.registerCustomer(
                        "Thor", "thor@gmail.com", shortPassword, "93334444"),
                "Reject Short Password");

        expectIllegalArgument(
                () -> authService.registerCustomer(
                        "Thor", "thor@gmail.com", longPassword, "93334444"),
                "Reject Long Password");

        // Test Duplicate Email
        expectIllegalArgument(
                () -> authService.registerCustomer(
                        "Thor", "tonystark@gmail.com", password, "93334444"),
                "Reject Duplicate Registration Email");

        expectIllegalArgument(
                () -> authService.registerCustomer(
                        "Thor", "TONYSTARK@gmail.com", password, "93334444"),
                "Reject Case-Insensitive Duplicate Registration Email");

        // Test Login Failures
        check(authService.login("tonystark@gmail.com", "WrongPassword") == null,
                "Reject Incorrect Password");

        check(authService.login("unknown@example.com", password) == null,
                "Reject Unknown User");

        // Test Case Sensitivity
        check(authService.login("TONYSTARK@gmail.com", password) == customer,
                "Case-Insensitive Email Login");

        check(authService.login("tonystark@gmail.com", "pizzalover3000!2026") == null,
                "Case-Sensitive Password Verification");

        // Test Input Validation
        expectIllegalArgument(
                () -> new AuthenticationService(null),
                "Reject Null User Repository");

        expectIllegalArgument(
                () -> authService.registerCustomer(
                        "Thor", "thor@gmail.com", null, "93334444"),
                "Reject Null Registration Password");

        expectIllegalArgument(
                () -> authService.registerCustomer(
                        "Thor", "thor@gmail.com", "   ", "93334444"),
                "Reject Blank Registration Password");

        expectIllegalArgument(
                () -> authService.login(null, password),
                "Reject Null Login Email");

        expectIllegalArgument(
                () -> authService.login("   ", password),
                "Reject Blank Login Email");

        expectIllegalArgument(
                () -> authService.login("tonystark@gmail.com", null),
                "Reject Null Login Password");

        expectIllegalArgument(
                () -> authService.login("tonystark@gmail.com", "   "),
                "Reject Blank Login Password");

        // Test State Preservation
        check(repository.getAllUsers().size() == 4,
                "Preserve Repository After Failed Registrations");

        check(repository.getUserById(1) == customer,
                "Preserve Original Customer");

        check(repository.getUserById(100) == staff,
                "Preserve Original Staff");

        System.out.println("Authentication Service Tests Passed!");
    }

    private static void testRepositoryDependencyInjection() {
        UserRepository repo1 = new UserRepository();
        UserRepository repo2 = new UserRepository();

        AuthenticationService auth1 = new AuthenticationService(repo1);
        AuthenticationService auth2 = new AuthenticationService(repo1);
        AuthenticationService auth3 = new AuthenticationService(repo2);

        String password = "PizzaLover3000!2026";

        // Register Customer Through auth1
        Customer customer = auth1.registerCustomer(
                "Tony Stark",
                "tonystark@gmail.com",
                password,
                "90008000");

        // Test Shared Repository
        check(repo1.getUserById(customer.getId()) == customer,
                "Use Injected Repository");
        check(auth2.login("tonystark@gmail.com", password) == customer,
                "Share Repository Between Services");

        // Test Independent Repository
        check(repo2.getAllUsers().isEmpty(),
                "Independent Repository Remains Empty");
        check(auth3.login("tonystark@gmail.com", password) == null,
                "Prevent Shared State Across Repositories");

        System.out.println("Repository Dependency Injection Tests Passed!");
    }
}
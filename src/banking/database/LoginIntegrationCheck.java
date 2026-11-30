package banking.database;

import banking.Customer;
import banking.SavingsAccount;

public class LoginIntegrationCheck {

    public static void main(String[] args) throws Exception {

        // Initialize database
        DatabaseInitializer.initialize();

        CustomerDAO customerDAO = new CustomerDAO();
        AccountDAO accountDAO = new AccountDAO();

        // Generate unique test identifiers
        String id = String.valueOf(System.currentTimeMillis());

        String customerId = "LOGIN" + id;
        String accountNumber = "LGS" + id;

        String email = "login." + id + "@example.com";

        // Test login credentials
        String password = "TestPass123!";

        // Generate secure password credentials
        String salt = PasswordUtil.generateSalt();
        String hash = PasswordUtil.hashPassword(password, salt);

        // Create customer
        Customer customer = new Customer(
            customerId,
            "Integration",
            "Tester",
            "71000000",
            email
        );

        boolean customerCreated =
            customerDAO.create(customer, hash, salt);

        System.out.println("CUSTOMER CREATED: " + customerCreated);

        if (!customerCreated) {
            throw new IllegalStateException("Customer creation failed.");
        }

        // Create savings account
        SavingsAccount account = new SavingsAccount(
            accountNumber,
            2500.00,
            customer
        );

        boolean accountCreated = accountDAO.create(account);

        System.out.println("ACCOUNT CREATED: " + accountCreated);

        if (!accountCreated) {
            customerDAO.deleteById(customerId);
            throw new IllegalStateException("Account creation failed.");
        }

        // Verify stored credentials
        CustomerDAO.CustomerCredentials credentials =
            customerDAO.findCredentialsById(customerId);

        boolean passwordVerified =
            credentials != null &&
            PasswordUtil.verifyPassword(
                password,
                credentials.passwordHash(),
                credentials.passwordSalt()
            );

        System.out.println("PASSWORD VERIFICATION: " + passwordVerified);

        // Display login details
        System.out.println("\n===== TEST LOGIN DETAILS =====");
        System.out.println("Customer ID: " + customerId);
        System.out.println("Password: " + password);
        System.out.println("Account Number: " + accountNumber);
        System.out.println("Initial Balance: BWP 2500.00");
        System.out.println("==============================");
    }
}

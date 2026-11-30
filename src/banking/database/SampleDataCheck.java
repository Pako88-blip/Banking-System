
package banking.database;

import banking.Customer;
import banking.SavingsAccount;

public class SampleDataCheck {

    public static void main(String[] args) throws Exception {

        DatabaseInitializer.initialize();

        CustomerDAO customerDAO = new CustomerDAO();
        AccountDAO accountDAO = new AccountDAO();

        String password = "TestPass123!";

        String[] firstNames = {
            "John", "Mary", "Peter", "Sarah", "David",
            "Grace", "James", "Linda", "Michael", "Emma"
        };

        String[] lastNames = {
            "Smith", "Jones", "Brown", "Wilson", "Taylor",
            "Thomas", "Moore", "Martin", "White", "Clark"
        };

        System.out.println("\n===== SAMPLE CUSTOMERS =====");

        for (int i = 0; i < 10; i++) {

            String number = String.format("%02d", i + 1);

            String customerId = "CUS" + number;
            String accountNumber = "ACC" + number;
            String email = "customer" + number + "@example.com";

            String salt = PasswordUtil.generateSalt();
            String hash = PasswordUtil.hashPassword(password, salt);

            Customer customer = new Customer(
                customerId,
                firstNames[i],
                lastNames[i],
                "7100000" + number,
                email
            );

            boolean customerCreated =
                customerDAO.create(customer, hash, salt);

            if (!customerCreated) {
                throw new IllegalStateException(
                    "Could not create customer: " + customerId
                );
            }

            SavingsAccount account = new SavingsAccount(
                accountNumber,
                1000.00 + (i * 500),
                customer
            );

            boolean accountCreated = accountDAO.create(account);

            if (!accountCreated) {
                customerDAO.deleteById(customerId);
                throw new IllegalStateException(
                    "Could not create account: " + accountNumber
                );
            }

            System.out.println("\nCustomer: "
                + firstNames[i] + " " + lastNames[i]);

            System.out.println("Customer ID: " + customerId);
            System.out.println("Account Number: " + accountNumber);
            System.out.println("Balance: BWP " + account.getBalance());
        }

        System.out.println("\n10 SAMPLE CUSTOMERS CREATED SUCCESSFULLY.");
        System.out.println("Shared test password: " + password);
    }
}

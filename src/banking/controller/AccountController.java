
package banking.controller;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

import banking.Account;
import banking.SavingsAccount;
import banking.database.AccountDAO;
import banking.database.TransactionDAO;
import banking.database.TransactionDAO.TransactionRecord;

public class AccountController {

    private final AccountDAO accountDAO;
    private final TransactionDAO transactionDAO;

    public AccountController() {
        this.accountDAO = new AccountDAO();
        this.transactionDAO = new TransactionDAO();
    }

    // DEPOSIT
    public Account deposit(String accountNumber, BigDecimal amount)
            throws SQLException {

        validateAmount(amount);

        Account account = accountDAO.findByAccountNumber(accountNumber);

        if (account == null) {
            throw new IllegalArgumentException("Account not found.");
        }

        account.deposit(amount.doubleValue());

        saveTransaction(account, "DEPOSIT", amount);

        return account;
    }

    // WITHDRAW
    public Account withdraw(String accountNumber, BigDecimal amount)
            throws SQLException {

        validateAmount(amount);

        Account account = accountDAO.findByAccountNumber(accountNumber);

        if (account == null) {
            throw new IllegalArgumentException("Account not found.");
        }

        if (account instanceof SavingsAccount) {
            throw new IllegalArgumentException(
                "Withdrawals are not allowed from savings accounts."
            );
        }

        if (amount.doubleValue() > account.getBalance()) {
            throw new IllegalArgumentException("Insufficient funds.");
        }

        account.withdraw(amount.doubleValue());

        saveTransaction(account, "WITHDRAWAL", amount);

        return account;
    }

    // TRANSACTION HISTORY
    public List<TransactionRecord> getTransactionHistory(
            String accountNumber) throws SQLException {

        return transactionDAO.findByAccountNumber(accountNumber);
    }

    // VALIDATE AMOUNT
    private void validateAmount(BigDecimal amount) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                "Amount must be greater than zero."
            );
        }
    }

    // SAVE UPDATED BALANCE AND TRANSACTION
    private void saveTransaction(
            Account account, String type, BigDecimal amount)
            throws SQLException {

        if (!accountDAO.updateBalance(
                account.getAccountNumber(), account.getBalance())) {

            throw new SQLException("Could not update account balance.");
        }

        if (!transactionDAO.create(
                account.getAccountNumber(),
                type,
                amount,
                BigDecimal.valueOf(account.getBalance()))) {

            throw new SQLException("Could not record transaction.");
        }
    }
}

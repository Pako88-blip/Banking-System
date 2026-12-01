
package banking.view;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

import banking.Account;
import banking.controller.AccountController;
import banking.database.TransactionDAO.TransactionRecord;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class AccountView {

    private final AccountController controller = new AccountController();

    public VBox createView(Account account) {

        Account[] currentAccount = {account};

        Label title = new Label("BANKING SYSTEM");
        Label customer = new Label(
            "Customer: " + account.getOwner().getFullName()
        );
        Label accountNumber = new Label(
            "Account Number: " + account.getAccountNumber()
        );

        Label balance = new Label();
        balance.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        TextField amountField = new TextField();
        amountField.setPromptText("Enter amount (BWP)");

        Button depositButton = new Button("Deposit");
        Button withdrawButton = new Button("Withdraw");

        TextArea history = new TextArea();
        history.setEditable(false);
        history.setPromptText("Transaction history");
        history.setPrefRowCount(8);

        Runnable refresh = () -> {
            balance.setText(
                "Balance: BWP " +
                String.format("%.2f", currentAccount[0].getBalance())
            );

            try {
                List<TransactionRecord> records =
                    controller.getTransactionHistory(
                        currentAccount[0].getAccountNumber()
                    );

                StringBuilder text = new StringBuilder();

                for (TransactionRecord record : records) {
                    text.append(record.getTransactionDate())
                        .append(" | ")
                        .append(record.getTransactionType())
                        .append(" | BWP ")
                        .append(record.getAmount())
                        .append(" | Balance: BWP ")
                        .append(record.getBalanceAfter())
                        .append("\n");
                }

                history.setText(text.toString());

            } catch (SQLException exception) {
                showError("Could not load transaction history.");
            }
        };

        depositButton.setOnAction(event -> {
            currentAccount[0] = processOperation(
                amountField, currentAccount[0], true
            );
            refresh.run();
        });

        withdrawButton.setOnAction(event -> {
            currentAccount[0] = processOperation(
                amountField, currentAccount[0], false
            );
            refresh.run();
        });

        HBox buttons = new HBox(10, depositButton, withdrawButton);

        VBox layout = new VBox(
            15,
            title,
            customer,
            accountNumber,
            balance,
            new Separator(),
            new Label("Account Operations"),
            amountField,
            buttons,
            new Separator(),
            new Label("Transaction History"),
            history
        );

        layout.setPadding(new Insets(20));

        refresh.run();

        return layout;
    }

    private Account processOperation(
            TextField field,
            Account account,
            boolean deposit) {

        try {
            BigDecimal amount = new BigDecimal(field.getText().trim());

            Account updatedAccount;

            if (deposit) {
                updatedAccount = controller.deposit(
                    account.getAccountNumber(), amount
                );
            } else {
                updatedAccount = controller.withdraw(
                    account.getAccountNumber(), amount
                );
            }

            field.clear();

            new Alert(
                Alert.AlertType.INFORMATION,
                "Transaction successful."
            ).showAndWait();

            return updatedAccount;

        } catch (NumberFormatException exception) {
            showError("Please enter a valid amount.");

        } catch (IllegalArgumentException | SQLException exception) {
            showError(exception.getMessage());
        }

        return account;
    }

    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }
}

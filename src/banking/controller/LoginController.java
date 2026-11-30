package banking.controller;

import java.sql.SQLException;
import java.util.List;

import banking.Account;
import banking.database.AccountDAO;
import banking.database.CustomerDAO;
import banking.database.CustomerDAO.CustomerCredentials;
import banking.database.PasswordUtil;
import banking.view.AccountView;
import banking.view.LoginView;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class LoginController {

    private final LoginView loginView;
    private final CustomerDAO customerDAO;
    private final AccountDAO accountDAO;

    public LoginController(LoginView loginView) {
        this.loginView = loginView;
        this.customerDAO = new CustomerDAO();
        this.accountDAO = new AccountDAO();

        loginView.getLoginButton().setOnAction(event -> handleLogin());
    }

    private void handleLogin() {

        String customerId = loginView.getCustomerId().trim();
        String password = loginView.getPassword();

        if (customerId.isBlank() || password.isBlank()) {
            showAlert(
                Alert.AlertType.WARNING,
                "Login Required",
                "Please enter your Customer ID and password."
            );
            return;
        }

        try {
            CustomerCredentials credentials =
                customerDAO.findCredentialsById(customerId);

            if (credentials == null ||
                !PasswordUtil.verifyPassword(
                    password,
                    credentials.passwordHash(),
                    credentials.passwordSalt()
                )) {

                showAlert(
                    Alert.AlertType.ERROR,
                    "Login Failed",
                    "Invalid Customer ID or password."
                );
                return;
            }

            List<Account> accounts =
                accountDAO.findByCustomerId(customerId);

            if (accounts.isEmpty()) {
                showAlert(
                    Alert.AlertType.INFORMATION,
                    "No Accounts Found",
                    "Your login was successful, but no accounts are linked to your profile."
                );
                return;
            }

            AccountView accountView = new AccountView();

            Scene accountScene = new Scene(
                accountView.createView(accounts.get(0)),
                500,
                400
            );

            Stage stage = (Stage) loginView
                .getLoginButton()
                .getScene()
                .getWindow();

            stage.setTitle("Banking System - Account");
            stage.setScene(accountScene);

        } catch (SQLException exception) {

            exception.printStackTrace();

            showAlert(
                Alert.AlertType.ERROR,
                "Database Error",
                "Unable to process login. Please try again."
            );
        }
    }

    private void showAlert(
            Alert.AlertType type,
            String title,
            String message) {

        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

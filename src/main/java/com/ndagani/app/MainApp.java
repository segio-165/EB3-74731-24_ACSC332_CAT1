
package com.ndagani.app;

import com.ndagani.dao.UserDAO;
import com.ndagani.model.User;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import javax.swing.SwingUtilities;

public class MainApp extends Application {

    private final UserDAO userDAO = new UserDAO();

    @Override
    public void start(Stage primaryStage) {
        showLogin(primaryStage);
    }

    // ==========================================
    // LOGIN SCREEN
    // ==========================================

    private void showLogin(Stage stage) {

        Label title = new Label("NDAGANI AGROVET");

        title.setStyle(
                "-fx-font-size: 28px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: darkgreen;"
        );

        Label subtitle = new Label(
                "Point of Sale Management System"
        );

        Label loginHeading = new Label("USER LOGIN");

        loginHeading.setStyle(
                "-fx-font-size: 20px;" +
                        "-fx-font-weight: bold;"
        );

        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter username");
        usernameField.setMaxWidth(280);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter password");
        passwordField.setMaxWidth(280);

        Button loginButton = new Button("LOGIN");
        loginButton.setMaxWidth(280);

        loginButton.setStyle(
                "-fx-background-color: darkgreen;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 15px;" +
                        "-fx-font-weight: bold;"
        );

        Label messageLabel = new Label();

        loginButton.setOnAction(event -> {

            String username = usernameField.getText().trim();
            String password = passwordField.getText();

            if (username.isEmpty() || password.isEmpty()) {

                messageLabel.setText(
                        "Please enter username and password."
                );

                messageLabel.setStyle("-fx-text-fill: red;");
                return;
            }

            User user = userDAO.login(username, password);

            if (user != null) {

                showDashboard(stage, user);

            } else {

                messageLabel.setText(
                        "Invalid username or password."
                );

                messageLabel.setStyle("-fx-text-fill: red;");
                passwordField.clear();
            }
        });

        VBox loginLayout = new VBox(
                15,
                title,
                subtitle,
                loginHeading,
                usernameField,
                passwordField,
                loginButton,
                messageLabel
        );

        loginLayout.setAlignment(Pos.CENTER);
        loginLayout.setPadding(new Insets(30));

        loginLayout.setStyle(
                "-fx-background-color: #f4f8f4;"
        );

        Scene scene = new Scene(loginLayout, 650, 500);

        stage.setTitle("Nd agani Agrovet - Login");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.setMaximized(false);
        stage.show();
    }

    // ==========================================
    // ROLE-BASED DASHBOARDS
    // ==========================================

    private void showDashboard(Stage stage, User user) {

        String role = user.getRole();

        if (role == null) {
            role = "UNKNOWN";
        }

        String normalizedRole = role.trim().toUpperCase();

        Label welcome = new Label(
                "Welcome, " + user.getUsername()
        );

        welcome.setStyle(
                "-fx-font-size: 24px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: darkgreen;"
        );

        Label roleLabel = new Label(
                "Your role: " + normalizedRole
        );

        Label dashboardTitle = new Label();
        Label moduleDescription = new Label();

        // Cashier button
        Button posButton = new Button("OPEN POINT OF SALE");

        styleButton(posButton);

        // Supervisor/Admin button
        Button backOfficeButton = new Button(
                "OPEN BACK OFFICE MANAGEMENT"
        );

        styleButton(backOfficeButton);

        // Role-specific dashboard configuration
        switch (normalizedRole) {

            case "CASHIER":

                dashboardTitle.setText("CASHIER DASHBOARD");

                moduleDescription.setText(
                        "Available Modules:\n\n" +
                                "1. Point of Sale\n" +
                                "2. Product Selection\n" +
                                "3. Shopping Cart\n" +
                                "4. Cash and M-Pesa Payments\n" +
                                "5. Receipt Generation"
                );

                posButton.setOnAction(event -> {

                    // Enforce cashier role
                    if (!"CASHIER".equals(normalizedRole)) {
                        return;
                    }

                    PosScreen posScreen = new PosScreen(
                            stage,
                            user,
                            () -> showDashboard(stage, user)
                    );

                    posScreen.show();
                });

                break;

            case "SUPERVISOR":

                dashboardTitle.setText("SUPERVISOR DASHBOARD");

                moduleDescription.setText(
                        "Available Modules:\n\n" +
                                "1. Product Management\n" +
                                "2. Stock Monitoring\n" +
                                "3. Sales Reports\n" +
                                "4. Low Stock Monitoring"
                );

                backOfficeButton.setOnAction(event -> {

                    openBackOffice(normalizedRole);
                });

                break;

            case "ADMIN":

                dashboardTitle.setText(
                        "ADMINISTRATOR DASHBOARD"
                );

                moduleDescription.setText(
                        "Available Modules:\n\n" +
                                "1. User Management\n" +
                                "2. Product Management\n" +
                                "3. Sales Reports\n" +
                                "4. Stock Management\n" +
                                "5. System Administration"
                );

                backOfficeButton.setOnAction(event -> {

                    openBackOffice(normalizedRole);
                });

                break;

            default:

                dashboardTitle.setText("UNKNOWN ROLE");

                moduleDescription.setText(
                        "No dashboard assigned to this account."
                );

                break;
        }

        dashboardTitle.setStyle(
                "-fx-font-size: 21px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: darkgreen;"
        );

        moduleDescription.setStyle(
                "-fx-font-size: 15px;"
        );

        Button logoutButton = new Button("LOGOUT");

        logoutButton.setOnAction(event -> showLogin(stage));

        VBox dashboardLayout = new VBox(20);

        dashboardLayout.getChildren().addAll(
                welcome,
                roleLabel,
                dashboardTitle,
                moduleDescription
        );

        // Cashier sees POS button only
        if ("CASHIER".equals(normalizedRole)) {

            dashboardLayout.getChildren().add(posButton);
        }

        // Supervisor and Admin see Back-Office button
        if ("SUPERVISOR".equals(normalizedRole)
                || "ADMIN".equals(normalizedRole)) {

            dashboardLayout.getChildren().add(backOfficeButton);
        }

        dashboardLayout.getChildren().add(logoutButton);

        dashboardLayout.setAlignment(Pos.CENTER);
        dashboardLayout.setPadding(new Insets(30));

        dashboardLayout.setStyle(
                "-fx-background-color: #f4f8f4;"
        );

        Scene scene = new Scene(
                dashboardLayout,
                650,
                550
        );

        stage.setTitle(
                "Nd agani Agrovet - " + normalizedRole
        );

        stage.setScene(scene);
        stage.setResizable(false);
        stage.setMaximized(false);
        stage.show();
    }

    // ==========================================
    // OPEN BACK-OFFICE
    // ==========================================

    private void openBackOffice(String role) {

        String normalizedRole = role == null
                ? "UNKNOWN"
                : role.trim().toUpperCase();

        // Only Supervisor and Admin can open Back-Office
        if (!normalizedRole.equals("SUPERVISOR")
                && !normalizedRole.equals("ADMIN")) {

            return;
        }

        // Create Swing window on the Swing Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {

            BackOfficeFrame backOfficeFrame =
                    new BackOfficeFrame();

            backOfficeFrame.setVisible(true);
        });
    }

    // ==========================================
    // BUTTON STYLING
    // ==========================================

    private void styleButton(Button button) {

        button.setMinWidth(280);

        button.setStyle(
                "-fx-background-color: darkgreen;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 10px;"
        );
    }

    // ==========================================
    // MAIN METHOD
    // ==========================================

    public static void main(String[] args) {

        launch(args);
    }
}

package com.mtbs.view;

import com.mtbs.exception.MTBSException;
import com.mtbs.model.User;
import com.mtbs.service.AuthenticationService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;

public class LoginDialog extends Dialog<User> {

    private TextField usernameField;
    private PasswordField passwordField;
    private AuthenticationService authService;

    public LoginDialog() throws MTBSException {
        authService = AuthenticationService.getInstance();

        setTitle("🔒 Login Required");
        setHeaderText("Movie Ticket Booking System\nPlease login to continue");

        try {
            getDialogPane().getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        } catch (Exception e) {
            System.err.println("Could not load style.css for LoginDialog: " + e.getMessage());
        }

        initModality(Modality.APPLICATION_MODAL);
        setResizable(false);

        // UI Components
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        grid.setAlignment(Pos.CENTER);

        usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setPrefWidth(200);

        passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setPrefWidth(200);

        grid.add(new Label("Username:"), 0, 0);
        grid.add(usernameField, 1, 0);
        grid.add(new Label("Password:"), 0, 1);
        grid.add(passwordField, 1, 1);

        // Info section
        VBox infoBox = new VBox(5);
        infoBox.setAlignment(Pos.CENTER);
        infoBox.setPadding(new Insets(10, 0, 0, 0));

        Label infoLabel = new Label("Default Accounts:");
        infoLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: gray;");

        Label adminInfo = new Label("Admin: Raja / Raja1020");
        adminInfo.setStyle("-fx-font-size: 9px; -fx-text-fill: gray;");

        Label cashierInfo = new Label("Cashier: Roise / Roise1020");
        cashierInfo.setStyle("-fx-font-size: 9px; -fx-text-fill: gray;");

        infoBox.getChildren().addAll(infoLabel, adminInfo, cashierInfo);

        VBox content = new VBox(10);
        content.getChildren().addAll(grid, new Separator(), infoBox);
        content.setAlignment(Pos.CENTER);

        getDialogPane().setContent(content);

        // Buttons
        ButtonType loginButtonType = new ButtonType("Login", ButtonBar.ButtonData.OK_DONE);
        ButtonType exitButtonType = new ButtonType("Exit", ButtonBar.ButtonData.CANCEL_CLOSE);
        getDialogPane().getButtonTypes().addAll(loginButtonType, exitButtonType);

        // Enable/disable login button
        Button loginButton = (Button) getDialogPane().lookupButton(loginButtonType);
        loginButton.setDisable(true);

        usernameField.textProperty().addListener((observable, oldValue, newValue) -> {
            loginButton.setDisable(newValue.trim().isEmpty() || passwordField.getText().trim().isEmpty());
        });

        passwordField.textProperty().addListener((observable, oldValue, newValue) -> {
            loginButton.setDisable(newValue.trim().isEmpty() || usernameField.getText().trim().isEmpty());
        });

        // Enter key navigation
        usernameField.setOnAction(e -> passwordField.requestFocus());
        passwordField.setOnAction(e -> {
            if (!loginButton.isDisabled()) {
                loginButton.fire();
            }
        });

        // Result converter
        setResultConverter(dialogButton -> {
            if (dialogButton == loginButtonType) {
                try {
                    return authService.login(usernameField.getText().trim(), passwordField.getText().trim());
                } catch (MTBSException e) {
                    showError(e.getMessage());
                    return null;
                }
            } else if (dialogButton == exitButtonType) {
                System.exit(0);
            }
            return null;
        });

        usernameField.requestFocus();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        try {
            alert.getDialogPane().getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        } catch (Exception e) {
            // ignore
        }
        alert.setTitle("Login Failed");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public User showLoginDialog() {
        User user = null;
        while (user == null) {
            user = showAndWait().orElse(null);
        }
        return user;
    }
}

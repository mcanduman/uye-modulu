package com.ticaretodasi.firma.view;

import com.ticaretodasi.firma.MainApp;
import com.ticaretodasi.firma.model.User;
import com.ticaretodasi.firma.service.UserService;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.application.Platform;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.control.Label;
import javafx.util.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.io.InputStream;
import javafx.scene.control.Button; // Import Button
import javafx.scene.Node; // Import Node
import javafx.scene.input.KeyCode; // Import KeyCode
import java.util.ArrayList; // Import ArrayList
import java.util.List; // Import List
import org.controlsfx.control.Notifications; // Add this import
import javafx.geometry.Pos; // Add this import

public class LoginViewController {

    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Label dateTimeLabel;
    @FXML
    private ImageView logoImageView;
    @FXML
    private Button loginButton; // New FXML declaration
    @FXML
    private Button settingsButton; // New FXML declaration
    @FXML
    private Button closeButton; // New FXML declaration

    private MainApp mainApp;
    private UserService userService;
    private List<Node> navigableFields; // Declare navigableFields here

    public LoginViewController() {
        this.userService = new UserService();
        createDeveloperUserIfNotFound();
    }
    private void createDeveloperUserIfNotFound() {
        try {
            User developer = userService.findByUsername("Developer");
            if (developer == null) {
                User newDeveloper = new User("Developer", "123456", "developer");
                userService.registerUser(newDeveloper);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void initialize() {
        // Load the logo
        try {
            InputStream logoStream = getClass().getResourceAsStream("/images/logo.png");
            if (logoStream != null) {
                Image logo = new Image(logoStream);
                logoImageView.setImage(logo);
            } else {
                System.err.println("Logo file not found!");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Initialize the clock
        Timeline clock = new Timeline(new KeyFrame(Duration.ZERO, e -> {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
            dateTimeLabel.setText(LocalDateTime.now().format(formatter));
        }), new KeyFrame(Duration.seconds(1)));
        clock.setCycleCount(Animation.INDEFINITE);
        clock.play();

        // Initialize navigable fields list
        navigableFields = new ArrayList<>();
        navigableFields.add(usernameField);
        navigableFields.add(passwordField);
        navigableFields.add(loginButton);
        navigableFields.add(settingsButton);
        navigableFields.add(closeButton);

        // Add key event handlers to each navigable field
        for (int i = 0; i < navigableFields.size(); i++) {
            final int currentIndex = i;
            Node field = navigableFields.get(i);
            field.setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.DOWN) {
                    if (currentIndex < navigableFields.size() - 1) {
                        navigableFields.get(currentIndex + 1).requestFocus();
                        event.consume();
                    }
                } else if (event.getCode() == KeyCode.UP) {
                    if (currentIndex > 0) {
                        navigableFields.get(currentIndex - 1).requestFocus();
                        event.consume();
                    }
                } else if (event.getCode() == KeyCode.ENTER) {
                    if (field == loginButton) {
                        handleLogin();
                        event.consume();
                    } else if (field == settingsButton) {
                        handleSettings();
                        event.consume();
                    } else if (field == closeButton) {
                        handleClose();
                        event.consume();
                    } else { // For TextField and PasswordField, move to next field
                        if (currentIndex < navigableFields.size() - 1) {
                            navigableFields.get(currentIndex + 1).requestFocus();
                            event.consume();
                        }
                    }
                }
            });
        }
    }

    public void setMainApp(MainApp mainApp) {
        this.mainApp = mainApp;
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        System.out.println("Giriş denemesi: Kullanıcı adı = " + username);

        User user = userService.authenticate(username, password);

        if (user != null) {
            System.out.println("Giriş başarılı: " + username);
            mainApp.setCurrentUser(user);
            mainApp.showWelcomeView();
        } else {
            System.out.println("Giriş başarısız: " + username);
            showAlert(Alert.AlertType.ERROR, "Giriş Başarısız", "Kullanıcı adı veya şifre hatalı.", "Lütfen bilgilerinizi kontrol edip tekrar deneyin.");
        }
    }

    private void showAlert(Alert.AlertType alertType, String title, String header, String content) {
        if (alertType == Alert.AlertType.CONFIRMATION) {
            Alert alert = new Alert(alertType);
            alert.initOwner(mainApp.getPrimaryStage());
            alert.setTitle(title);
            alert.setHeaderText(header);
            alert.setContentText(content);
            alert.showAndWait();
        } else {
            // Use ControlsFX Notifications for non-confirmation alerts
            Platform.runLater(() -> {
                Notifications.create()
                        .title(title)
                        .text(content)
                        .position(Pos.TOP_RIGHT) // Or another suitable position
                        .hideAfter(Duration.seconds(5)) // Auto-hide after 5 seconds
                        .onAction(event -> { /* Optional: action when notification is clicked */ })
                        .show(); // Show without blocking
            });
        }
    }

    @FXML
    private void handleClose() {
        Platform.exit();
    }

    @FXML
    private void handleSettings() {
        if (mainApp != null) {
            mainApp.showSettingsView();
        }
    }
}
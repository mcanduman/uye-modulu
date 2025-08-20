package com.ticaretodasi.firma.view;

import com.ticaretodasi.firma.model.User;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class UserEditDialogController {

    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private ComboBox<String> roleComboBox;

    private Stage dialogStage;
    private User user;
    private boolean okClicked = false;

    @FXML
    private void initialize() {
        roleComboBox.setItems(FXCollections.observableArrayList("admin", "personel"));
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setUser(User user) {
        this.user = user;

        usernameField.setText(user.getUsername());
        passwordField.setText(user.getPassword()); // This will be the hashed password for existing users
        roleComboBox.getSelectionModel().select(user.getRole());

        // Disable username field for existing users
        if (user.getUsername() != null && !user.getUsername().isEmpty()) {
            usernameField.setEditable(false);
        }
    }

    public boolean isOkClicked() {
        return okClicked;
    }

    @FXML
    private void handleOk() {
        if (isInputValid()) {
            user.setUsername(usernameField.getText());
            // Only update password if it's changed (for existing users) or set for new users
            if (!passwordField.getText().isEmpty()) {
                user.setPassword(passwordField.getText());
            }
            user.setRole(roleComboBox.getSelectionModel().getSelectedItem());

            okClicked = true;
            dialogStage.close();
        }
    }

    @FXML
    private void handleCancel() {
        dialogStage.close();
    }

    private boolean isInputValid() {
        String errorMessage = "";

        if (usernameField.getText() == null || usernameField.getText().length() == 0) {
            errorMessage += "Geçerli bir kullanıcı adı giriniz!\n";
        }
        // For new users, password is required. For existing users, it's optional if not changed.
        if (user.getUsername() == null || user.getUsername().isEmpty()) { // New user
            if (passwordField.getText() == null || passwordField.getText().length() == 0) {
                errorMessage += "Geçerli bir şifre giriniz!\n";
            }
        }
        if (roleComboBox.getSelectionModel().getSelectedItem() == null) {
            errorMessage += "Lütfen bir rol seçiniz!\n";
        }

        if (errorMessage.length() == 0) {
            return true;
        } else {
            // Show the error message.
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
            alert.initOwner(dialogStage);
            alert.setTitle("Geçersiz Alanlar");
            alert.setHeaderText("Lütfen geçersiz alanları düzeltin");
            alert.setContentText(errorMessage);

            alert.showAndWait();

            return false;
        }
    }
}

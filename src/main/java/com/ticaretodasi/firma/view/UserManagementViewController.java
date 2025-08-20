package com.ticaretodasi.firma.view;

import com.ticaretodasi.firma.MainApp;
import com.ticaretodasi.firma.model.User;
import com.ticaretodasi.firma.service.UserService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;
import java.util.Optional;

public class UserManagementViewController {

    @FXML
    private TableView<User> userTable;
    @FXML
    private TableColumn<User, String> usernameColumn;
    @FXML
    private TableColumn<User, String> roleColumn;
    @FXML
    private Button newUserButton;
    @FXML
    private Button editUserButton;
    @FXML
    private Button deleteUserButton;

    private MainApp mainApp;
    private UserService userService;
    private ObservableList<User> userData = FXCollections.observableArrayList();

    public UserManagementViewController() {
        this.userService = new UserService();
    }

    @FXML
    private void initialize() {
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        roleColumn.setCellValueFactory(new PropertyValueFactory<>("role"));

        loadUserData();
    }

    public void setMainApp(MainApp mainApp) {
        this.mainApp = mainApp;
        // Admin veya Developer olmayan kullanıcılar için butonları devre dışı bırak
        if (mainApp.getCurrentUser() != null &&
            !(mainApp.getCurrentUser().getRole().equals("admin") ||
              mainApp.getCurrentUser().getRole().equals("developer"))) {
            newUserButton.setDisable(true);
            editUserButton.setDisable(true);
            deleteUserButton.setDisable(true);
        }
    }

    private void loadUserData() {
        userData.clear();
        userData.addAll(userService.findAllUsers());
        userTable.setItems(userData);
    }

    @FXML
    private void handleNewUser() {
        String currentUserRole = mainApp.getCurrentUser() != null ? mainApp.getCurrentUser().getRole() : "";

        if (!currentUserRole.equals("admin") && !currentUserRole.equals("developer")) {
            showUnauthorizedAlert();
            return;
        }

        User tempUser = new User(null, null, "personel"); // Default role
        boolean okClicked = mainApp.showUserEditDialog(tempUser);
        if (okClicked) {
            // Admin cannot create another admin
            if (currentUserRole.equals("admin") && tempUser.getRole().equals("admin")) {
                showAlert(Alert.AlertType.ERROR, "Yetkisiz İşlem", "Yönetici rolündeki bir kullanıcı, başka bir yönetici oluşturamaz.");
                return;
            }
            try {
                userService.registerUser(tempUser);
                loadUserData();
                showAlert(Alert.AlertType.INFORMATION, "Başarılı", "Kullanıcı başarıyla eklendi.");
            } catch (SQLException e) {
                showAlert(Alert.AlertType.ERROR, "Hata", "Kullanıcı eklenirken bir hata oluştu: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleEditUser() {
        String currentUserRole = mainApp.getCurrentUser() != null ? mainApp.getCurrentUser().getRole() : "";

        if (!currentUserRole.equals("admin") && !currentUserRole.equals("developer")) {
            showUnauthorizedAlert();
            return;
        }

        User selectedUser = userTable.getSelectionModel().getSelectedItem();
        if (selectedUser != null) {
            try {
                // Fetch the original user from the database to get its original role
                User originalUser = userService.findByUsername(selectedUser.getUsername());
                if (originalUser == null) {
                    showAlert(Alert.AlertType.ERROR, "Hata", "Kullanıcı bulunamadı.");
                    return;
                }

                // Store original password and role to check if they changed
                String originalPassword = originalUser.getPassword();
                String originalRole = originalUser.getRole();

                // Admin cannot edit a developer's information
                if (currentUserRole.equals("admin") && originalRole.equals("developer")) {
                    showAlert(Alert.AlertType.ERROR, "Yetkisiz İşlem", "Yönetici rolündeki bir kullanıcı, geliştirici rolündeki bir kullanıcının bilgilerini değiştiremez.");
                    return;
                }

                boolean okClicked = mainApp.showUserEditDialog(selectedUser);
                if (okClicked) {
                    // Admin cannot change another admin's role
                    if (currentUserRole.equals("admin") && originalRole.equals("admin") && !selectedUser.getRole().equals(originalRole)) {
                        showAlert(Alert.AlertType.ERROR, "Yetkisiz İşlem", "Yönetici rolündeki bir kullanıcı, başka bir yöneticinin rolünü değiştiremez.");
                        return;
                    }

                    boolean passwordChanged = !originalPassword.equals(selectedUser.getPassword());
                    userService.updateUser(selectedUser, passwordChanged);
                    loadUserData();
                    showAlert(Alert.AlertType.INFORMATION, "Başarılı", "Kullanıcı bilgileri güncellendi.");
                }
            } catch (SQLException e) {
                showAlert(Alert.AlertType.ERROR, "Hata", "Kullanıcı güncellenirken bir hata oluştu: " + e.getMessage());
            }
        } else {
            showAlert(Alert.AlertType.WARNING, "Seçim Yok", "Lütfen tablodan bir kullanıcı seçin.");
        }
    }

    @FXML
    private void handleDeleteUser() {
        String currentUserRole = mainApp.getCurrentUser() != null ? mainApp.getCurrentUser().getRole() : "";

        if (!currentUserRole.equals("admin") && !currentUserRole.equals("developer")) {
            showUnauthorizedAlert();
            return;
        }
        User selectedUser = userTable.getSelectionModel().getSelectedItem();
        if (selectedUser != null) {
            if (showConfirmationAlert("Kullanıcıyı Sil", "Bu kullanıcıyı silmek istediğinizden emin misiniz?\n" + selectedUser.getUsername())) {
                try {
                    userService.deleteUser(selectedUser.getUsername());
                    loadUserData();
                    showAlert(Alert.AlertType.INFORMATION, "Başarılı", "Kullanıcı başarıyla silindi.");
                } catch (SQLException e) {
                    showAlert(Alert.AlertType.ERROR, "Hata", "Kullanıcı silinirken bir hata oluştu: " + e.getMessage());
                }
            }
        } else {
            showAlert(Alert.AlertType.WARNING, "Seçim Yok", "Lütfen tablodan bir kullanıcı seçin.");
        }
    }

    @FXML
    private void handleGoBack() {
        mainApp.showWelcomeView(); // Or wherever you want to go back
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.initOwner(mainApp.getPrimaryStage());
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private boolean showConfirmationAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.initOwner(mainApp.getPrimaryStage());
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    private void showUnauthorizedAlert() {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.initOwner(mainApp.getPrimaryStage());
        alert.setTitle("Yetkisiz İşlem");
        alert.setHeaderText("Yetkiniz Dışında Bir İşlem Denemesi");
        alert.setContentText("Bu işlemi gerçekleştirmek için yönetici yetkisine sahip olmanız gerekmektedir.");
        alert.showAndWait();
    }
}

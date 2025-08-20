package com.ticaretodasi.firma;

import com.ticaretodasi.firma.model.Belge;
import com.ticaretodasi.firma.model.Bilgi;
import com.ticaretodasi.firma.model.Egitim;
import com.ticaretodasi.firma.model.Firma;
import com.ticaretodasi.firma.model.User;
import com.ticaretodasi.firma.view.*;
import javafx.animation.FadeTransition;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.application.Platform;

import java.io.IOException;
import java.io.File;
import java.io.FileOutputStream;
import java.awt.Desktop;
import java.util.List;
import java.util.function.Supplier;
import java.util.Stack; // Add this import
import javafx.scene.input.KeyCode; // Add this import
import javafx.scene.input.KeyEvent; // Add this import
import javafx.scene.input.KeyCombination; // Add this import

public class MainApp extends Application {

    private Stage primaryStage;
    private StackPane rootLayout;
    private User currentUser;
    private boolean isDarkMode = false;
    private List<Firma> lastSearchResult;
    private Firma lastSearchCriteria;
    private FirmaBulViewController firmaBulViewController; // Cache the controller
    // private Node firmaBulViewRoot; // Removed caching
    // private FirmaBulViewController firmaBulViewController; // Removed caching

    private Stack<String> viewHistory = new Stack<>(); // View history stack
    private long lastEscapePressTime = 0;
    private static final long DOUBLE_PRESS_TIME_THRESHOLD = 500; // milliseconds

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.primaryStage.setTitle("Üye Modülü");

        rootLayout = new StackPane();
        Scene scene = new Scene(rootLayout);
        primaryStage.setScene(scene);
        applyTheme();

        primaryStage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH); // Disable default ESC for full screen

        // Global Escape and F11 key handler
        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                goBack(); // Go back to previous view on single ESCAPE press
                event.consume(); // Consume the event to prevent default behavior
            } else if (event.getCode() == KeyCode.F11) { // F11 for full-screen toggle
                primaryStage.setFullScreen(!primaryStage.isFullScreen());
                event.consume(); // Consume the event
            }
        });

        this.primaryStage.setFullScreen(true);
        primaryStage.show();
        showLoginView(); // This will now push to history
    }

    private <T> T showView(String fxmlFile, boolean addToHistory) {
        try {
            if (addToHistory) {
                viewHistory.push(fxmlFile);
            }
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource(fxmlFile));
            Node newView = loader.load();
            rootLayout.getChildren().clear();
            rootLayout.getChildren().add(newView);
            T controller = loader.getController();

            // Set mainApp for the controller and restore state if applicable
            if (controller instanceof LoginViewController) {
                ((LoginViewController) controller).setMainApp(this);
            } else if (controller instanceof WelcomeViewController) {
                ((WelcomeViewController) controller).setMainApp(this);
            } else if (controller instanceof FirmaBulViewController) {
                ((FirmaBulViewController) controller).setMainApp(this);
                // Restore search criteria and data if coming back from history
                if (lastSearchResult != null) {
                    System.out.println("MainApp: Restoring FirmaBulView with " + lastSearchResult.size() + " results.");
                    ((FirmaBulViewController) controller).setFirmaData(lastSearchResult);
                }
                if (lastSearchCriteria != null) {
                    ((FirmaBulViewController) controller).setSearchCriteria(lastSearchCriteria);
                }
            } else if (controller instanceof FirmaDetayViewController) {
                // Note: Restoring FirmaDetayView state (the 'firma' object) is complex with current history.
                // For now, it will load the FXML, but the 'firma' object won't be automatically set if coming from history.
                // A more robust solution would involve storing the Firma object in the history stack.
                ((FirmaDetayViewController) controller).setMainApp(this);
            } else if (controller instanceof UserManagementViewController) {
                ((UserManagementViewController) controller).setMainApp(this);
            } else if (controller instanceof SettingsViewController) {
                ((SettingsViewController) controller).setMainApp(this);
            }
            // Add other controllers here as needed

            return controller;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    // Overload for existing calls that don't specify history (default to adding to history)
    private <T> T showView(String fxmlFile) {
        return showView(fxmlFile, true);
    }

    public boolean isDarkMode() {
        return isDarkMode;
    }

    public List<Firma> getLastSearchResult() {
        return lastSearchResult;
    }

    public void setLastSearchResult(List<Firma> lastSearchResult) {
        this.lastSearchResult = lastSearchResult;
    }

    public Firma getLastSearchCriteria() {
        return lastSearchCriteria;
    }

    public void setLastSearchCriteria(Firma lastSearchCriteria) {
        this.lastSearchCriteria = lastSearchCriteria;
    }

    public void setDarkMode(boolean isDarkMode) {
        this.isDarkMode = isDarkMode;
        applyTheme();
    }

    private void applyTheme() {
        if (primaryStage.getScene() != null) {
            primaryStage.getScene().getStylesheets().clear();
            if (isDarkMode) {
                primaryStage.getScene().getStylesheets().add(getClass().getResource("/dark-mode.css").toExternalForm());
            } else {
                primaryStage.getScene().getStylesheets().add(getClass().getResource("/light-mode.css").toExternalForm());
            }
        }
    }

    public Stage getPrimaryStage() {
        return primaryStage;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User currentUser) {
        this.currentUser = currentUser;
    }

    public void showLoginView() {
        LoginViewController controller = showView("view/LoginView.fxml", true);
        if (controller != null) {
            controller.setMainApp(this);
        }
    }

    public void showWelcomeView() {
        // Removed caching logic
        WelcomeViewController controller = showView("view/WelcomeView.fxml", true);
        if (controller != null) {
            controller.setMainApp(this);
        }
    }

    public void showFirmaOverview(java.util.List<Firma> firmaList) {
        MainViewController controller = showView("view/MainView.fxml", true);
        if (controller != null) {
            controller.setMainApp(this);
            if (firmaList != null) {
                controller.setFirmaData(firmaList);
            }
        }
    }

    public void showFirmaOverview() {
        showFirmaOverview(null);
    }

    public void showFirmaDetayView(Firma firma) {
        FirmaDetayViewController controller = showView("view/FirmaDetayView.fxml", true);
        if (controller != null) {
            controller.setMainApp(this);
            controller.setFirma(firma);
        }
    }

    public boolean showFirmaEditDialog(Firma firma) {
        return showEditDialog("view/FirmaEditDialog.fxml", "Firma Düzenle", firma, (controller, stage) -> {
            FirmaEditDialogController firmaController = (FirmaEditDialogController) controller;
            firmaController.setDialogStage(stage);
            firmaController.setFirma(firma);
            firmaController.setMainApp(this);
            return firmaController::isKaydetClicked;
        });
    }

    public boolean showEgitimEditDialog(Egitim egitim) {
        return showEditDialog("view/EgitimEditDialog.fxml", "Eğitim Düzenle", egitim, (controller, stage) -> {
            EgitimEditDialogController egitimController = (EgitimEditDialogController) controller;
            egitimController.setDialogStage(stage);
            egitimController.setEgitim(egitim);
            return egitimController::isKaydetClicked;
        });
    }

    public boolean showBilgiEditDialog(Bilgi bilgi) {
        return showEditDialog("view/BilgiEditDialog.fxml", "Bilgi Düzenle", bilgi, (controller, stage) -> {
            BilgiEditDialogController bilgiController = (BilgiEditDialogController) controller;
            bilgiController.setDialogStage(stage);
            bilgiController.setBilgi(bilgi);
            return bilgiController::isKaydetClicked;
        });
    }

    public boolean showBelgeEditDialog(Belge belge) {
        return showEditDialog("view/BelgeEditDialog.fxml", "Belge Düzenle", belge, (controller, stage) -> {
            BelgeEditDialogController belgeController = (BelgeEditDialogController) controller;
            belgeController.setDialogStage(stage);
            belgeController.setBelge(belge);
            belgeController.setMainApp(this);
            return belgeController::isKaydetClicked;
        });
    }

    public void showUserManagementView() {
        UserManagementViewController controller = showView("view/UserManagementView.fxml", true);
        if (controller != null) {
            controller.setMainApp(this);
        }
    }

    public boolean showUserEditDialog(User user) {
        return showEditDialog("view/UserEditDialog.fxml", "Kullanıcı Düzenle", user, (controller, stage) -> {
            UserEditDialogController userController = (UserEditDialogController) controller;
            userController.setDialogStage(stage);
            userController.setUser(user);
            return userController::isOkClicked;
        });
    }

    public void showSettingsView() {
        SettingsViewController controller = showView("view/SettingsView.fxml", true);
        if (controller != null) {
            controller.setMainApp(this);
        }
    }

    public void showDuyurularView() {
        DuyuruViewController controller = showView("view/DuyuruView.fxml", true);
        if (controller != null) {
            // No specific setMainApp for DuyuruViewController needed based on its current implementation
            // If DuyuruViewController needs MainApp access in the future, add setMainApp method there.
        }
    }

    private <T> boolean showEditDialog(String fxmlFile, String title, T object, DialogControllerInitializer<T> initializer) {
        try {
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource(fxmlFile));
            Parent page = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle(title);
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(primaryStage);
            Scene scene = new Scene(page);
            dialogStage.setScene(scene);

            Object controller = loader.getController();
            Supplier<Boolean> kaydetClickedSupplier = initializer.initialize(controller, dialogStage);

            dialogStage.showAndWait();

            return kaydetClickedSupplier.get();
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    @FunctionalInterface
    interface DialogControllerInitializer<T> {
        Supplier<Boolean> initialize(Object controller, Stage stage);
    }

    public void goBack() {
        if (viewHistory.size() > 1) { // Need at least two views in history to go back
            viewHistory.pop(); // Remove current view from history
            String previousViewFxml = viewHistory.peek(); // Get the FXML of the previous view without removing it

            if ("view/FirmaBulView.fxml".equals(previousViewFxml)) {
                showFirmaBulView(); // Use the cached instance
            } else {
                showView(previousViewFxml, false); // Load previous view, but don't add to history again
            }
        } else if (viewHistory.size() == 1) { // Only one view left (likely LoginView)
            Platform.exit(); // If at the first view, exit the application
        }
    }

    public void showFirmaEkleView() {
        System.out.println("MainApp: showFirmaEkleView called.");
        FirmaEkleViewController controller = showView("view/FirmaEkleView.fxml", true);
        if (controller != null) {
            System.out.println("MainApp: FirmaEkleViewController loaded successfully.");
            controller.setMainApp(this);
        }
    }

    public void showFirmaBulView() {
        if (firmaBulViewController == null) {
            try {
                FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("view/FirmaBulView.fxml"));
                Node firmaBulViewRoot = loader.load();
                firmaBulViewController = loader.getController();
                firmaBulViewController.setMainApp(this);
                viewHistory.push("view/FirmaBulView.fxml"); // Add to history only on first load
                rootLayout.getChildren().clear();
                rootLayout.getChildren().add(firmaBulViewRoot);
            } catch (IOException e) {
                e.printStackTrace();
                return;
            }
        } else {
            rootLayout.getChildren().clear();
            rootLayout.getChildren().add(firmaBulViewController.getFirmaBulViewRoot()); // Assuming a getter for the root node
            // Ensure it's in history if not already (e.g., if navigating from another view)
            if (viewHistory.isEmpty() || !viewHistory.peek().equals("view/FirmaBulView.fxml")) {
                viewHistory.push("view/FirmaBulView.fxml");
            }
        }

        // Always update the controller with the latest persistent data
        if (lastSearchResult != null) {
            firmaBulViewController.setFirmaData(lastSearchResult);
        }
        if (lastSearchCriteria != null) {
            firmaBulViewController.setSearchCriteria(lastSearchCriteria);
        }
    }

    public void showBelgeGoruntuleView(Belge belge) {
        if (belge == null || belge.getDosyaIcerik() == null) {
            System.err.println("MainApp: Belge veya belge içeriği boş olduğu için açılamadı.");
            // Optionally show an alert to the user
            return;
        }

        try {
            // Attempt to get file extension from belge.getDosyaAdi()
            String fileExtension = "";
            if (belge.getDosyaAdi() != null) {
                int dotIndex = belge.getDosyaAdi().lastIndexOf('.');
                if (dotIndex > 0 && dotIndex < belge.getDosyaAdi().length() - 1) {
                    fileExtension = "." + belge.getDosyaAdi().substring(dotIndex + 1);
                }
            }

            File tempFile = File.createTempFile("temp_doc_", fileExtension);
            tempFile.deleteOnExit();
            try (FileOutputStream fos = new FileOutputStream(tempFile)) {
                fos.write(belge.getDosyaIcerik());
            }
            System.out.println("MainApp: Belge geçici dosyaya yazıldı: " + tempFile.getAbsolutePath());

            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(tempFile);
                System.out.println("MainApp: Belge varsayılan uygulama ile açıldı.");
            } else {
                System.err.println("MainApp: Masaüstü işlemleri desteklenmiyor. Belge açılamadı.");
                // Optionally show an alert to the user
            }
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("MainApp: Belge açılırken hata oluştu: " + e.getMessage());
            // Optionally show an alert to the user
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
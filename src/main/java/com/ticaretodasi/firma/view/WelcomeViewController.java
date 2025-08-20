package com.ticaretodasi.firma.view;

import com.ticaretodasi.firma.MainApp;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.control.Label;
import javafx.util.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class WelcomeViewController {

    @FXML
    private Button userManagementButton;
    @FXML
    private Label dateTimeLabel;

    private MainApp mainApp;

    public void setMainApp(MainApp mainApp) {
        this.mainApp = mainApp;
        System.out.println("WelcomeViewController: setMainApp çağrıldı.");
        if (mainApp.getCurrentUser() != null) {
            System.out.println("WelcomeViewController: Mevcut Kullanıcı: " + mainApp.getCurrentUser().getUsername() + ", Rol: " + mainApp.getCurrentUser().getRole());
            if (mainApp.getCurrentUser().getRole().equalsIgnoreCase("admin") ||
                mainApp.getCurrentUser().getRole().equalsIgnoreCase("developer")) {
                userManagementButton.setVisible(true);
                userManagementButton.setManaged(true);
                System.out.println("WelcomeViewController: Kullanıcı admin veya developer, buton görünür yapıldı.");
            } else {
                userManagementButton.setVisible(false);
                userManagementButton.setManaged(false);
                System.out.println("WelcomeViewController: Kullanıcı admin veya developer değil, buton gizlendi.");
            }
        } else {
            System.out.println("WelcomeViewController: Mevcut Kullanıcı null.");
            userManagementButton.setVisible(false);
            userManagementButton.setManaged(false);
        }
    }

    @FXML
    private void initialize() {
        Timeline clock = new Timeline(new KeyFrame(Duration.ZERO, e -> {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
            dateTimeLabel.setText(LocalDateTime.now().format(formatter));
        }), new KeyFrame(Duration.seconds(1)));
        clock.setCycleCount(Animation.INDEFINITE);
        clock.play();
    }

    @FXML
    private void handleFirmaBul() {
        if (mainApp != null) {
            mainApp.showFirmaBulView();
        }
    }

    @FXML
    private void handleFirmaEkleDuzenle() {
        System.out.println("WelcomeViewController: handleFirmaEkleDuzenle called.");
        if (mainApp != null) {
            mainApp.showFirmaEkleView();
        } else {
            System.out.println("WelcomeViewController: mainApp is null, cannot show Firma Ekle view.");
        }
    }

    @FXML
    private void handleUserManagement() {
        System.out.println("WelcomeViewController: handleUserManagement çağrıldı.");
        if (mainApp != null) {
            mainApp.showUserManagementView();
        } else {
            System.out.println("WelcomeViewController: mainApp null, kullanıcı yönetimi gösterilemiyor.");
        }
    }

    @FXML
    private void handleLogout() {
        if (mainApp != null) {
            mainApp.showLoginView();
        }
    }

    @FXML
    private void handleShowDuyurular() {
        if (mainApp != null) {
            mainApp.showDuyurularView();
        }
    }
}
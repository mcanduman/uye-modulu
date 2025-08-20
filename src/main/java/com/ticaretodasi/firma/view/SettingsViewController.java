package com.ticaretodasi.firma.view;

import com.ticaretodasi.firma.MainApp;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;

public class SettingsViewController {

    @FXML
    private CheckBox darkModeCheckBox;

    private MainApp mainApp;

    public void setMainApp(MainApp mainApp) {
        this.mainApp = mainApp;
        // Mevcut tema ayarını yükle
        darkModeCheckBox.setSelected(mainApp.isDarkMode());

        // CheckBox durumunda değişiklik olduğunda temayı güncelle
        darkModeCheckBox.selectedProperty().addListener((observable, oldValue, newValue) -> {
            mainApp.setDarkMode(newValue);
        });
    }

    @FXML
    private void handleBack() {
        if (mainApp != null) {
            mainApp.showLoginView(); // Ayarlar ekranından giriş ekranına dön
        }
    }
}

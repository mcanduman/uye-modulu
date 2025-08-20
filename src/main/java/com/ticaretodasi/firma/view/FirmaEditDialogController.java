package com.ticaretodasi.firma.view;

import com.ticaretodasi.firma.MainApp;
import com.ticaretodasi.firma.model.Firma;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.collections.FXCollections;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class FirmaEditDialogController {

    private static final List<String> MESLEK_KOLLARI = Arrays.asList(
            "1-meslek kolu",
            "2-meslek kolu",
            "3-meslek kolu",
            "4-meslek kolu",
            "5-meslek kolu",
            "6-meslek kolu",
            "7-meslek kolu",
            "8-meslek kolu",
            "9-meslek kolu",
            "10-meslek kolu",
            "11-meslek kolu",
            "12-meslek kolu",
            "13-meslek kolu",
            "14-meslek kolu"
    );

    @FXML
    private TextField firmaAdiField;
    
    @FXML
    private ComboBox<String> sektorComboBox;
    @FXML
    private TextField iletisimTelefonuField;
    @FXML
    private TextField kurumsalTelefonField;
    @FXML
    private TextField iletisimMailField;
    @FXML
    private TextField kurumsalMailField;
    @FXML
    private TextField adresField;
    @FXML
    private TextField uyeNoField;
    @FXML
    private TextField firmaNoField;
    @FXML
    private TextField mersisNoField;
    @FXML
    private TextField vergiNoField;
    @FXML
    private ComboBox<String> uyrukComboBox;
    @FXML
    private TextField naceKoduField;
    @FXML
    private Button kaydetButton;

    private Stage dialogStage;
    private Firma firma;
    private boolean kaydetClicked = false;
    private MainApp mainApp;

    @FXML
    private void initialize() {
        sektorComboBox.setItems(FXCollections.observableArrayList(MESLEK_KOLLARI));
        uyrukComboBox.setItems(FXCollections.observableArrayList("TC Vatandaşı", "Yabancı Uyruklu"));

        naceKoduField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null) return;
            String text = newValue.replaceAll("[^\\d]", "");
            if (text.length() > 6) {
                text = text.substring(0, 6);
            }

            String formattedText;
            if (text.length() > 4) {
                formattedText = text.substring(0, 2) + "." + text.substring(2, 4) + "." + text.substring(4);
            } else if (text.length() > 2) {
                formattedText = text.substring(0, 2) + "." + text.substring(2);
            } else {
                formattedText = text;
            }

            if (!formattedText.equals(newValue)) {
                final String finalText = formattedText;
                javafx.application.Platform.runLater(() -> {
                    naceKoduField.setText(finalText);
                    naceKoduField.positionCaret(finalText.length());
                });
            }
        });

        mersisNoField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null) return;
            String text = newValue.replaceAll("[^\\d]", "");
            if (text.length() > 16) {
                text = text.substring(0, 16);
            }
            if (!text.equals(newValue)) {
                final String finalText = text;
                javafx.application.Platform.runLater(() -> {
                    mersisNoField.setText(finalText);
                    mersisNoField.positionCaret(finalText.length());
                });
            }
        });

        vergiNoField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null) return;
            String text = newValue.replaceAll("[^\\d]", "");
            int maxLength = uyrukComboBox.getSelectionModel().getSelectedItem() != null && uyrukComboBox.getSelectionModel().getSelectedItem().equals("TC Vatandaşı") ? 11 : 10;
            if (text.length() > maxLength) {
                text = text.substring(0, maxLength);
            }
            if (!text.equals(newValue)) {
                final String finalText = text;
                javafx.application.Platform.runLater(() -> {
                    vergiNoField.setText(finalText);
                    vergiNoField.positionCaret(finalText.length());
                });
            }
        });
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setMainApp(MainApp mainApp) {
        this.mainApp = mainApp;
        if (mainApp.getCurrentUser() != null && mainApp.getCurrentUser().getRole().equals("personel")) {
            kaydetButton.setDisable(true);
        } else {
            kaydetButton.setDisable(false);
        }
    }

    public void setFirma(Firma firma) {
        this.firma = firma;

        firmaAdiField.setText(firma.getFirmaAdi());
        sektorComboBox.setValue(firma.getSektor());
        iletisimTelefonuField.setText(firma.getIletisimTelefonu());
        kurumsalTelefonField.setText(firma.getKurumsalTelefon());
        iletisimMailField.setText(firma.getIletisimMail());
        kurumsalMailField.setText(firma.getKurumsalMail());
        adresField.setText(firma.getAdres());
        uyeNoField.setText(firma.getUyeNo());
        firmaNoField.setText(firma.getFirmaNo());
        mersisNoField.setText(firma.getMersisNo());
        vergiNoField.setText(firma.getVergiNo());
        naceKoduField.setText(firma.getNaceKodu());

        
    }

    public boolean isKaydetClicked() {
        return kaydetClicked;
    }

    

    @FXML
    private void handleKaydet() {
        if (mainApp.getCurrentUser() != null && mainApp.getCurrentUser().getRole().equals("personel")) {
            showUnauthorizedAlert();
            return;
        }
        if (isInputValid()) {
            firma.setFirmaAdi(firmaAdiField.getText());
            firma.setSektor(sektorComboBox.getValue());
            firma.setIletisimTelefonu(iletisimTelefonuField.getText());
            firma.setKurumsalTelefon(kurumsalTelefonField.getText());
            firma.setIletisimMail(iletisimMailField.getText());
            firma.setKurumsalMail(kurumsalMailField.getText());
            firma.setAdres(adresField.getText());
            firma.setUyeNo(uyeNoField.getText());
            firma.setFirmaNo(firmaNoField.getText());
            firma.setMersisNo(mersisNoField.getText());
            firma.setVergiNo(vergiNoField.getText());
            firma.setNaceKodu(naceKoduField.getText());
            

            kaydetClicked = true;
            dialogStage.close();
        }
    }

    @FXML
    private void handleGeri() {
        dialogStage.close();
    }

    private boolean isInputValid() {
        String errorMessage = "";

        if (firmaAdiField.getText() == null || firmaAdiField.getText().isEmpty()) {
            errorMessage += "Firma adı boş olamaz!\n";
        }
        if (uyeNoField.getText() == null || uyeNoField.getText().isEmpty()) {
            errorMessage += "Üye No boş olamaz!\n";
        }
        if (firmaNoField.getText() == null || firmaNoField.getText().isEmpty()) {
            errorMessage += "Firma No boş olamaz!\n";
        }

        if (errorMessage.length() == 0) {
            return true;
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.initOwner(dialogStage);
            alert.setTitle("Geçersiz Alanlar");
            alert.setHeaderText("Lütfen geçersiz alanları düzeltin");
            alert.setContentText(errorMessage);

            alert.showAndWait();

            return false;
        }
    }

    private void showUnauthorizedAlert() {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.initOwner(dialogStage);
        alert.setTitle("Yetkisiz İşlem");
        alert.setHeaderText("Yetkiniz Dışında Bir İşlem Denemesi");
        alert.setContentText("Yaptığınız işlem sorumluluğunuz kapsamında değil, üst birime danışınız.");
        alert.showAndWait();
    }

    private void showAlert(Alert.AlertType alertType, String title, String header, String content) {
        Alert alert = new Alert(alertType);
        alert.initOwner(dialogStage);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
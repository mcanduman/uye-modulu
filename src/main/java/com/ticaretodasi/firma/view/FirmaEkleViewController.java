package com.ticaretodasi.firma.view;

import com.ticaretodasi.firma.MainApp;
import com.ticaretodasi.firma.model.Firma;
import com.ticaretodasi.firma.service.FirmaService;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.ComboBox;
import javafx.scene.Node;
import javafx.scene.input.KeyCode;

import javafx.collections.FXCollections;
import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;
import java.time.LocalDate;

import java.util.UUID;
import javafx.scene.image.ImageView;
import javafx.scene.image.Image;
import javafx.stage.FileChooser;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

public class FirmaEkleViewController {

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
    private TextField uyeNoField;
    @FXML
    private TextField firmaNoField;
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
    private TextField mersisNoField;
    @FXML
    private TextField vergiNoField;
    @FXML
    private ComboBox<String> uyrukComboBox;
    @FXML
    private TextField naceKoduField;
    @FXML
    private Button saveButton;

    private MainApp mainApp;
    private FirmaService firmaService;
    private List<Node> navigableFields;
    

    public FirmaEkleViewController() {
        this.firmaService = new FirmaService();
    }

    @FXML
    private void initialize() {
        sektorComboBox.setItems(FXCollections.observableArrayList(MESLEK_KOLLARI));
        uyrukComboBox.setItems(FXCollections.observableArrayList("TC Vatandaşı", "Yabancı Uyruklu"));

        naceKoduField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null) return;
            String text = newValue.replaceAll("[^a-zA-Z0-9]", "").toUpperCase();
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

        addNumericListener(iletisimTelefonuField);
        addNumericListener(kurumsalTelefonField);
        addNumericListener(uyeNoField);
        addNumericListener(firmaNoField);

        // Initialize navigable fields list
        navigableFields = new ArrayList<>();
        navigableFields.add(firmaAdiField);
        navigableFields.add(uyeNoField);
        navigableFields.add(firmaNoField);
        navigableFields.add(sektorComboBox);
        navigableFields.add(iletisimTelefonuField);
        navigableFields.add(kurumsalTelefonField);
        navigableFields.add(iletisimMailField);
        navigableFields.add(kurumsalMailField);
        navigableFields.add(adresField);
        navigableFields.add(mersisNoField);
        navigableFields.add(vergiNoField);
        navigableFields.add(uyrukComboBox);
        navigableFields.add(naceKoduField);
        navigableFields.add(saveButton);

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
                    if (field == saveButton) {
                        handleSave();
                        event.consume();
                    } else if (currentIndex < navigableFields.size() - 1) {
                        navigableFields.get(currentIndex + 1).requestFocus();
                        event.consume();
                    } else {
                        handleSave(); // If it's the last field and Enter is pressed, save.
                        event.consume();
                    }
                }
            });
        }
    }

    private void addNumericListener(TextField textField) {
        textField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && !newValue.matches("\\d*")) {
                textField.setText(newValue.replaceAll("[^\\d]", ""));
            }
        });
    }

    public void setMainApp(MainApp mainApp) {
        this.mainApp = mainApp;
        if (mainApp.getCurrentUser() != null && mainApp.getCurrentUser().getRole().equals("personel")) {
            saveButton.setDisable(true);
        } else {
            saveButton.setDisable(false);
        }
    }

    

    @FXML
    private void handleSave() {
        if (mainApp.getCurrentUser() != null && mainApp.getCurrentUser().getRole().equals("personel")) {
            showUnauthorizedAlert();
            return;
        }

        if (isInputValid()) {
            String uyeNo = uyeNoField.getText().trim();
            String firmaNo = firmaNoField.getText().trim();

            if (!firmaService.searchFirms(uyeNo, "", "", "", "", "", "").isEmpty()) {
                showAlert(Alert.AlertType.ERROR, "Hata", "Üye Numarası Mevcut", "Bu üye numarası zaten başka bir firmaya ait.");
                return;
            }

            if (!firmaService.searchFirms("", firmaNo, "", "", "", "", "").isEmpty()) {
                showAlert(Alert.AlertType.ERROR, "Hata", "Firma Numarası Mevcut", "Bu firma numarası zaten başka bir firmaya ait.");
                return;
            }

            Firma yeniFirma = new Firma();
            yeniFirma.setId(UUID.randomUUID().toString());
            yeniFirma.setFirmaAdi(firmaAdiField.getText());
            yeniFirma.setUyeNo(uyeNo);
            yeniFirma.setFirmaNo(firmaNo);
            yeniFirma.setSektor(sektorComboBox.getSelectionModel().getSelectedItem());
            yeniFirma.setIletisimTelefonu(iletisimTelefonuField.getText());
            yeniFirma.setKurumsalTelefon(kurumsalTelefonField.getText());
            yeniFirma.setIletisimMail(iletisimMailField.getText());
            yeniFirma.setKurumsalMail(kurumsalMailField.getText());
            yeniFirma.setAdres(adresField.getText());
            yeniFirma.setMersisNo(mersisNoField.getText());
            yeniFirma.setVergiNo(vergiNoField.getText());
            yeniFirma.setNaceKodu(naceKoduField.getText());
            yeniFirma.setCreationDate(LocalDate.now().toString());
            

            try {
                firmaService.save(yeniFirma);
                showAlert(Alert.AlertType.INFORMATION, "Başarılı", "Firma Kaydedildi", "Yeni firma başarıyla veritabanına eklendi.");
                mainApp.showWelcomeView();
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Veritabanı Hatası", "Kayıt Başarısız", "Firma kaydedilirken bir hata oluştu: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleGoToMainMenu() {
        mainApp.showWelcomeView();
    }

    private boolean isInputValid() {
        StringBuilder errorMessage = new StringBuilder();

        if (firmaAdiField.getText() == null || firmaAdiField.getText().isEmpty()) {
            errorMessage.append("Firma adı boş bırakılamaz!\n");
        }
        if (uyeNoField.getText() == null || uyeNoField.getText().isEmpty()) {
            errorMessage.append("Üye numarası boş bırakılamaz!\n");
        }
        if (firmaNoField.getText() == null || firmaNoField.getText().isEmpty()) {
            errorMessage.append("Firma numarası boş bırakılamaz!\n");
        }
        if (sektorComboBox.getSelectionModel().getSelectedItem() == null || sektorComboBox.getSelectionModel().getSelectedItem().isEmpty()) {
            errorMessage.append("Sektör boş bırakılamaz!\n");
        }
        if (mersisNoField.getText() == null || mersisNoField.getText().isEmpty()) {
            errorMessage.append("Mersis No boş bırakılamaz!\n");
        }
        if (naceKoduField.getText() == null || naceKoduField.getText().isEmpty()) {
            errorMessage.append("Nace Kodu boş bırakılamaz!\n");
        }
        if (vergiNoField.getText() == null || vergiNoField.getText().isEmpty()) {
            errorMessage.append("Vergi No boş bırakılamaz!\n");
        }
        if (uyrukComboBox.getSelectionModel().getSelectedItem() == null || uyrukComboBox.getSelectionModel().getSelectedItem().isEmpty()) {
            errorMessage.append("Uyruk boş bırakılamaz!\n");
        }

        if (mersisNoField.getText() != null && !mersisNoField.getText().isEmpty() && mersisNoField.getText().length() != 16) {
            errorMessage.append("Mersis No 16 haneli olmalıdır!\n");
        }

        if (vergiNoField.getText() != null && !vergiNoField.getText().isEmpty()) {
            int expectedLength = "TC Vatandaşı".equals(uyrukComboBox.getSelectionModel().getSelectedItem()) ? 11 : 10;
            if (vergiNoField.getText().length() != expectedLength) {
                errorMessage.append("Vergi No ").append(expectedLength).append(" haneli olmalıdır!\n");
            }
        }

        if (naceKoduField.getText() != null && !naceKoduField.getText().isEmpty() && !naceKoduField.getText().matches("^[A-Z0-9]{2}\\.[A-Z0-9]{2}\\.[A-Z0-9]{2}$")) {
            errorMessage.append("Nace Kodu XX.XX.XX formatında olmalıdır!\n");
        }
        if (iletisimMailField.getText() != null && !iletisimMailField.getText().isEmpty() && !isValidEmail(iletisimMailField.getText())) {
            errorMessage.append("Geçersiz iletişim mail formatı!\n");
        }
        if (kurumsalMailField.getText() != null && !kurumsalMailField.getText().isEmpty() && !isValidEmail(kurumsalMailField.getText())) {
            errorMessage.append("Geçersiz kurumsal mail formatı!\n");
        }

        if (errorMessage.length() == 0) {
            return true;
        } else {
            showAlert(Alert.AlertType.ERROR, "Geçersiz Alanlar", "Lütfen hatalı alanları düzeltin", errorMessage.toString());
            return false;
        }
    }

    private boolean isValidEmail(String email) {
        String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
        return email.matches(emailRegex);
    }

    private void showAlert(Alert.AlertType alertType, String title, String header, String content) {
        Platform.runLater(() -> {
            Alert alert = new Alert(alertType);
            alert.initOwner(mainApp.getPrimaryStage());
            alert.setTitle(title);
            alert.setHeaderText(header);
            alert.setContentText(content);
            alert.showAndWait();
        });
    }

    private void showUnauthorizedAlert() {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.initOwner(mainApp.getPrimaryStage());
            alert.setTitle("Yetkisiz İşlem");
            alert.setHeaderText("Yetkiniz Dışında Bir İşlem Denemesi");
            alert.setContentText("Yaptığınız işlem sorumluluğunuz kapsamında değil, üst birime danışınız.");
            alert.showAndWait();
        });
    }
}

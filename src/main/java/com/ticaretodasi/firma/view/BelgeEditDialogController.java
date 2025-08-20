package com.ticaretodasi.firma.view;

import com.ticaretodasi.firma.MainApp;
import com.ticaretodasi.firma.model.Belge;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.control.DateCell;
import java.time.LocalDate;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public class BelgeEditDialogController {

    @FXML
    private TextField belgeAdiField;
    @FXML
    private TextField belgeTuruField;
    @FXML
    private DatePicker verilisTarihiPicker;
    @FXML
    private TextField dosyaPathField;

    private Stage dialogStage;
    private Belge belge;
    private boolean kaydetClicked = false;
    private byte[] dosyaIcerik;
    private MainApp mainApp;

    @FXML
    private void initialize() {
        dosyaPathField.setOnDragOver(event -> {
            if (event.getGestureSource() != dosyaPathField && event.getDragboard().hasFiles()) {
                event.acceptTransferModes(TransferMode.COPY_OR_MOVE);
            }
            event.consume();
        });

        dosyaPathField.setOnDragDropped(event -> {
            Dragboard db = event.getDragboard();
            boolean success = false;
            if (db.hasFiles()) {
                File file = db.getFiles().get(0);
                dosyaPathField.setText(file.getAbsolutePath());
                try {
                    dosyaIcerik = Files.readAllBytes(file.toPath());
                    belge.setDosyaAdi(file.getName());
                } catch (IOException e) {
                    e.printStackTrace();
                }
                success = true;
            }
            event.setDropCompleted(success);
            event.consume();
        });

        // Disable future dates for verilisTarihiPicker
        verilisTarihiPicker.setDayCellFactory(picker -> new DateCell() {
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                LocalDate today = LocalDate.now();
                setDisable(empty || date.compareTo(today) > 0 );
            }
        });
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setBelge(Belge belge) {
        this.belge = belge;

        belgeAdiField.setText(belge.getBelgeAdi());
        if (belge.getVerilisTarihi() != null) {
            verilisTarihiPicker.setValue(belge.getVerilisTarihi());
        }
        String currentBelgeTuru = belge.getBelgeTuru(); // Get current belgeTuru once

        if (belge.getDosyaAdi() != null) {
            dosyaPathField.setText(belge.getDosyaAdi());
            // Auto-detect belgeTuru from dosyaAdi
            String detectedType = getBelgeTypeFromExtension(getFileExtension(belge.getDosyaAdi()));
            if (detectedType != null && !detectedType.isEmpty()) {
                belgeTuruField.setText(detectedType);
            } else {
                // Fallback to existing belgeTuru (which is now the extension)
                // Convert the stored extension back to a descriptive type for display
                belgeTuruField.setText(getBelgeTypeFromExtension(currentBelgeTuru != null ? currentBelgeTuru : ""));
            }
        } else {
            // If no dosyaAdi, use existing belgeTuru (which is now the extension)
            // Convert the stored extension back to a descriptive type for display
            belgeTuruField.setText(getBelgeTypeFromExtension(currentBelgeTuru != null ? currentBelgeTuru : ""));
        }
        this.dosyaIcerik = belge.getDosyaIcerik();
    }

    public boolean isKaydetClicked() {
        return kaydetClicked;
    }

    public void setMainApp(MainApp mainApp) {
        this.mainApp = mainApp;
    }

    @FXML
    private void handleGoruntule() {
        if (belge != null && belge.getDosyaIcerik() != null) {
            if (mainApp != null) {
                mainApp.showBelgeGoruntuleView(belge);
            } else {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.initOwner(dialogStage);
                alert.setTitle("Uygulama Hatası");
                alert.setHeaderText("Ana uygulama referansı bulunamadı.");
                alert.setContentText("Belge görüntülenemiyor. Lütfen uygulamayı yeniden başlatın.");
                alert.showAndWait();
            }
        } else {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.initOwner(dialogStage);
            alert.setTitle("Görüntüleme Hatası");
            alert.setHeaderText("Dosya içeriği bulunamadı");
            alert.setContentText("Görüntülenecek bir dosya bulunamadı.");
            alert.showAndWait();
        }
    }

    @FXML
    private void handleKaydet() {
        if (isInputValid()) {
            belge.setBelgeAdi(belgeAdiField.getText());
            String fileExtension = getFileExtension(belge.getDosyaAdi());
            belge.setBelgeTuru(fileExtension);
            belge.setVerilisTarihi(verilisTarihiPicker.getValue());
            if (dosyaIcerik != null) {
                belge.setDosyaIcerik(dosyaIcerik);
            }

            kaydetClicked = true;
            dialogStage.close();
        }
    }

    @FXML
    private void handleIptal() {
        dialogStage.close();
    }

    @FXML
    private void handleDosyaSec() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Belge Seç");
        // Remove specific extension filters to allow all types
        // fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
        File selectedFile = fileChooser.showOpenDialog(dialogStage);
        if (selectedFile != null) {
            dosyaPathField.setText(selectedFile.getAbsolutePath());
            try {
                dosyaIcerik = Files.readAllBytes(selectedFile.toPath());
                belge.setDosyaAdi(selectedFile.getName());
                // Set belgeTuru to the raw extension
                belge.setBelgeTuru(getFileExtension(selectedFile.getName()));
            } catch (IOException e) {
                e.printStackTrace();
            }
            // Auto-detect belgeTuru for display
            String detectedType = getBelgeTypeFromExtension(getFileExtension(selectedFile.getName()));
            if (detectedType != null && !detectedType.isEmpty()) {
                belgeTuruField.setText(detectedType);
            }
        }
    }

    @FXML
    private void handleIndir() {
        if (belge.getDosyaIcerik() != null) {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Belgeyi Kaydet");
            fileChooser.setInitialFileName(belge.getDosyaAdi());
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
            File file = fileChooser.showSaveDialog(dialogStage);
            if (file != null) {
                try {
                    Files.write(file.toPath(), belge.getDosyaIcerik());
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        } else {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.initOwner(dialogStage);
            alert.setTitle("İndirme Hatası");
            alert.setHeaderText("Dosya içeriği bulunamadı");
            alert.setContentText("İndirilecek bir dosya bulunamadı.");
            alert.showAndWait();
        }
    }

    private boolean isInputValid() {
        String errorMessage = "";

        if (belgeAdiField.getText() == null || belgeAdiField.getText().isEmpty()) {
            errorMessage += "Belge adı boş olamaz!\n";
        }
        if (verilisTarihiPicker.getValue() == null) {
            errorMessage += "Veriliş tarihi boş olamaz!\n";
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

    private String getFileExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex == -1 || dotIndex == fileName.length() - 1) {
            return ""; // No extension or file name ends with a dot
        }
        return fileName.substring(dotIndex + 1).toLowerCase();
    }

    private String getBelgeTypeFromExtension(String extension) {
        switch (extension) {
            case "pdf":
                return "PDF Belgesi";
            case "txt":
                return "Metin Belgesi";
            case "doc":
            case "docx":
                return "Word Belgesi";
            case "xls":
            case "xlsx":
                return "Excel Belgesi";
            case "ppt":
            case "pptx":
                return "PowerPoint Belgesi";
            case "jpg":
            case "jpeg":
            case "png":
            case "gif":
                return "Resim Dosyası";
            default:
                return "Diğer Belge"; // Default for unknown types
        }
    }
}
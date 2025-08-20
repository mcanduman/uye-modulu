package com.ticaretodasi.firma.view;

import com.ticaretodasi.firma.model.Egitim;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.control.DateCell;
import java.time.LocalDate;
import javafx.stage.Stage;

public class EgitimEditDialogController {

    @FXML
    private TextField egitimAdiField;
    @FXML
    private DatePicker egitimTarihiPicker;
    @FXML
    private TextField egitmenField;

    private Stage dialogStage;
    private Egitim egitim;
    private boolean kaydetClicked = false;

    @FXML
    private void initialize() {
        // Disable future dates for egitimTarihiPicker
        egitimTarihiPicker.setDayCellFactory(picker -> new DateCell() {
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

    public void setEgitim(Egitim egitim) {
        this.egitim = egitim;

        egitimAdiField.setText(egitim.getEgitimAdi());
        egitmenField.setText(egitim.getEgitmen());
        if (egitim.getEgitimTarihi() != null) {
            egitimTarihiPicker.setValue(egitim.getEgitimTarihi());
        }
    }

    public boolean isKaydetClicked() {
        return kaydetClicked;
    }

    @FXML
    private void handleKaydet() {
        if (isInputValid()) {
            egitim.setEgitimAdi(egitimAdiField.getText());
            egitim.setEgitimTarihi(egitimTarihiPicker.getValue());
            egitim.setEgitmen(egitmenField.getText());

            kaydetClicked = true;
            dialogStage.close();
        }
    }

    @FXML
    private void handleIptal() {
        dialogStage.close();
    }

    private boolean isInputValid() {
        String errorMessage = "";

        if (egitimAdiField.getText() == null || egitimAdiField.getText().isEmpty()) {
            errorMessage += "Eğitim adı boş olamaz!\n";
        }
        if (egitimTarihiPicker.getValue() == null) {
            errorMessage += "Eğitim tarihi boş olamaz!\n";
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
}
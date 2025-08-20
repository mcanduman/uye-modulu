package com.ticaretodasi.firma.view;

import com.ticaretodasi.firma.model.Bilgi;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class BilgiEditDialogController {

    @FXML
    private TextField bilgiTuruField;
    @FXML
    private TextArea bilgiIcerigiArea;

    private Stage dialogStage;
    private Bilgi bilgi;
    private boolean kaydetClicked = false;

    @FXML
    private void initialize() {
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setBilgi(Bilgi bilgi) {
        this.bilgi = bilgi;

        bilgiTuruField.setText(bilgi.getBilgiTuru());
        bilgiIcerigiArea.setText(bilgi.getBilgiIcerigi());
    }

    public boolean isKaydetClicked() {
        return kaydetClicked;
    }

    @FXML
    private void handleKaydet() {
        if (isInputValid()) {
            bilgi.setBilgiTuru(bilgiTuruField.getText());
            bilgi.setBilgiIcerigi(bilgiIcerigiArea.getText());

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

        if (bilgiTuruField.getText() == null || bilgiTuruField.getText().isEmpty()) {
            errorMessage += "Bilgi türü boş olamaz!\n";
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
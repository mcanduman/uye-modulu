package com.ticaretodasi.firma.view;

import com.ticaretodasi.firma.model.Duyuru;
import com.ticaretodasi.firma.service.DuyuruService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDateTime;
import java.util.Optional;

public class DuyuruViewController {

    @FXML
    private TableView<Duyuru> duyuruTable;
    @FXML
    private TableColumn<Duyuru, String> baslikColumn;
    @FXML
    private TableColumn<Duyuru, String> yayinlayanColumn;
    @FXML
    private TableColumn<Duyuru, LocalDateTime> tarihColumn;

    @FXML
    private TextField baslikField;
    @FXML
    private TextArea icerikArea;
    @FXML
    private TextField yayinlayanField;

    private DuyuruService duyuruService;
    private ObservableList<Duyuru> duyuruData;

    public DuyuruViewController() {
        duyuruService = new DuyuruService();
    }

    @FXML
    private void initialize() {
        baslikColumn.setCellValueFactory(new PropertyValueFactory<>("baslik"));
        yayinlayanColumn.setCellValueFactory(new PropertyValueFactory<>("yayinlayan"));
        tarihColumn.setCellValueFactory(new PropertyValueFactory<>("tarih"));

        loadDuyurular();

        duyuruTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> showDuyuruDetails(newValue));
    }

    private void loadDuyurular() {
        duyuruData = FXCollections.observableArrayList(duyuruService.getAllDuyurular());
        duyuruTable.setItems(duyuruData);
    }

    private void showDuyuruDetails(Duyuru duyuru) {
        if (duyuru != null) {
            baslikField.setText(duyuru.getBaslik());
            icerikArea.setText(duyuru.getIcerik());
            yayinlayanField.setText(duyuru.getYayinlayan());
        } else {
            clearDuyuruDetails();
        }
    }

    private void clearDuyuruDetails() {
        baslikField.setText("");
        icerikArea.setText("");
        yayinlayanField.setText("");
    }

    @FXML
    private void handleNewDuyuru() {
        clearDuyuruDetails();
        duyuruTable.getSelectionModel().clearSelection();
    }

    @FXML
    private void handleSaveDuyuru() {
        String baslik = baslikField.getText();
        String icerik = icerikArea.getText();
        String yayinlayan = yayinlayanField.getText();

        if (baslik == null || baslik.trim().isEmpty() ||
            icerik == null || icerik.trim().isEmpty() ||
            yayinlayan == null || yayinlayan.trim().isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Hata", "Lütfen tüm alanları doldurun.");
            return;
        }

        Duyuru selectedDuyuru = duyuruTable.getSelectionModel().getSelectedItem();
        if (selectedDuyuru == null) {
            // New Duyuru
            Duyuru newDuyuru = new Duyuru(0, baslik, icerik, LocalDateTime.now(), yayinlayan);
            duyuruService.addDuyuru(newDuyuru);
            duyuruData.add(newDuyuru);
            showAlert(Alert.AlertType.INFORMATION, "Başarılı", "Duyuru başarıyla eklendi.");
        } else {
            // Update Duyuru
            selectedDuyuru.setBaslik(baslik);
            selectedDuyuru.setIcerik(icerik);
            selectedDuyuru.setYayinlayan(yayinlayan);
            // Tarih güncellenmiyor, çünkü duyuru oluşturulduğunda belirleniyor.
            duyuruService.updateDuyuru(selectedDuyuru);
            duyuruTable.refresh(); // Refresh the table to show updated data
            showAlert(Alert.AlertType.INFORMATION, "Başarılı", "Duyuru başarıyla güncellendi.");
        }
        loadDuyurular(); // Reload to ensure latest data and order
    }

    @FXML
    private void handleDeleteDuyuru() {
        Duyuru selectedDuyuru = duyuruTable.getSelectionModel().getSelectedItem();
        if (selectedDuyuru != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Onay");
            alert.setHeaderText("Duyuruyu Sil");
            alert.setContentText("Bu duyuruyu silmek istediğinizden emin misiniz?\n\nBaşlık: " + selectedDuyuru.getBaslik());

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                duyuruService.deleteDuyuru(selectedDuyuru.getId());
                duyuruData.remove(selectedDuyuru);
                clearDuyuruDetails();
                showAlert(Alert.AlertType.INFORMATION, "Başarılı", "Duyuru başarıyla silindi.");
            }
        } else {
            showAlert(Alert.AlertType.WARNING, "Uyarı", "Lütfen silmek için bir duyuru seçin.");
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
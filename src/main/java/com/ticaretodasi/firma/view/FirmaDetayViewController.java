package com.ticaretodasi.firma.view;

import com.ticaretodasi.firma.MainApp;
import com.ticaretodasi.firma.model.Belge;
import com.ticaretodasi.firma.model.Bilgi;
import com.ticaretodasi.firma.model.Egitim;
import com.ticaretodasi.firma.model.Firma;
import com.ticaretodasi.firma.service.BelgeService;
import com.ticaretodasi.firma.service.BilgiService;
import com.ticaretodasi.firma.service.EgitimService;
import com.ticaretodasi.firma.service.FirmaService;
import com.ticaretodasi.firma.service.RaporService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.util.Duration;
import org.controlsfx.control.Notifications;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public class FirmaDetayViewController {

    @FXML
    private TextField firmaAdiField;
    @FXML
    private TextField sektorField;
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
    private TextField naceKoduField;

    

    @FXML
    private TableView<Egitim> egitimTable;
    @FXML
    private TableColumn<Egitim, String> egitimAdiColumn;
    @FXML
    private TableColumn<Egitim, LocalDate> egitimTarihiColumn;
    @FXML
    private TableColumn<Egitim, String> egitmenColumn;
    @FXML
    private Button newEgitimButton;
    @FXML
    private Button editEgitimButton;
    @FXML
    private Button deleteEgitimButton;

    @FXML
    private TableView<Bilgi> bilgiTable;
    @FXML
    private TableColumn<Bilgi, String> bilgiTuruColumn;
    @FXML
    private TableColumn<Bilgi, String> bilgiIcerigiColumn;
    @FXML
    private Button newBilgiButton;
    @FXML
    private Button editBilgiButton;
    @FXML
    private Button deleteBilgiButton;

    @FXML
    private TableView<Belge> belgeTable;
    @FXML
    private TableColumn<Belge, String> belgeAdiColumn;
    @FXML
    private TableColumn<Belge, String> belgeTuruColumn;
    @FXML
    private TableColumn<Belge, LocalDate> verilisTarihiColumn;
    @FXML
    private Button newBelgeButton;
    @FXML
    private Button editBelgeButton;
    @FXML
    private Button deleteBelgeButton;

    @FXML
    private Button duzenleButton;

    private Firma firma;
    private MainApp mainApp;

    private EgitimService egitimService;
    private BilgiService bilgiService;
    private BelgeService belgeService;
    private RaporService raporService;
    private FirmaService firmaService;

    public FirmaDetayViewController() {
        this.egitimService = new EgitimService();
        this.bilgiService = new BilgiService();
        this.belgeService = new BelgeService();
        this.raporService = new RaporService();
        this.firmaService = new FirmaService();
    }

    @FXML
    private void initialize() {
        System.out.println("FirmaDetayViewController initialized");
        egitimAdiColumn.setCellValueFactory(new PropertyValueFactory<>("egitimAdi"));
        egitimTarihiColumn.setCellValueFactory(new PropertyValueFactory<>("egitimTarihi"));
        egitmenColumn.setCellValueFactory(new PropertyValueFactory<>("egitmen"));

        bilgiTuruColumn.setCellValueFactory(new PropertyValueFactory<>("bilgiTuru"));
        bilgiIcerigiColumn.setCellValueFactory(new PropertyValueFactory<>("bilgiIcerigi"));

        belgeAdiColumn.setCellValueFactory(new PropertyValueFactory<>("belgeAdi"));
        belgeTuruColumn.setCellValueFactory(new PropertyValueFactory<>("belgeTuru"));
        verilisTarihiColumn.setCellValueFactory(new PropertyValueFactory<>("verilisTarihi"));

        // Set placeholder for empty tables
        egitimTable.setPlaceholder(new Label("Henüz bir eğitim bilgisi bulunmamaktadır."));
        bilgiTable.setPlaceholder(new Label("Henüz bir diğer bilgi bulunmamaktadır."));
        belgeTable.setPlaceholder(new Label("Henüz bir belge bulunmamaktadır."));

        belgeTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                System.out.println("Belge tablosunda çift tıklandı.");
                handleEditBelge();
            }
        });

        duzenleButton.setOnAction(event -> handleDuzenle());

        // Initialize button states based on user role
        // This will be handled in setMainApp now
    }

    public void setFirma(Firma firma) {
        this.firma = firma;
        firmaAdiField.setText(firma.getFirmaAdi());
        sektorField.setText(firma.getSektor());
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

        

        loadAllData();
    }

    public void setMainApp(MainApp mainApp) {
        this.mainApp = mainApp;
        if (mainApp.getCurrentUser() != null && mainApp.getCurrentUser().getRole().equals("personel")) {
            newEgitimButton.setDisable(true);
            editEgitimButton.setDisable(true);
            deleteEgitimButton.setDisable(true);
            newBilgiButton.setDisable(true);
            editBilgiButton.setDisable(true);
            deleteBilgiButton.setDisable(true);
            newBelgeButton.setDisable(true);
            editBelgeButton.setDisable(true);
            deleteBelgeButton.setDisable(true);
        } else {
            newEgitimButton.setDisable(false);
            editEgitimButton.setDisable(false);
            deleteEgitimButton.setDisable(false);
            newBilgiButton.setDisable(false);
            editBilgiButton.setDisable(false);
            deleteBilgiButton.setDisable(false);
            newBelgeButton.setDisable(false);
            editBelgeButton.setDisable(false);
            deleteBelgeButton.setDisable(false);
        }
    }

    private void showUnauthorizedAlert() {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.initOwner(mainApp.getPrimaryStage());
        alert.setTitle("Yetkisiz İşlem");
        alert.setHeaderText("Yetkiniz Dışında Bir İşlem Denemesi");
        alert.setContentText("Yaptığınız işlem sorumluluğunuz kapsamında değil, üst birime danışınız.");
        alert.showAndWait();
    }

    private void loadAllData() {
        loadEgitimData();
        loadBilgiData();
        loadBelgeData();
    }

    private void loadEgitimData() {
        egitimTable.setItems(FXCollections.observableArrayList(egitimService.findByFirmaId(firma.getId())));
    }

    private void loadBilgiData() {
            if (mainApp.getCurrentUser() == null) return;

            String userRole = mainApp.getCurrentUser().getRole();
            if ("admin".equals(userRole) || "developer".equals(userRole)) {
                bilgiTable.setItems(FXCollections.observableArrayList(bilgiService.findByFirmaId(firma.getId())));
            } else {
                String userId = mainApp.getCurrentUser().getId();
                bilgiTable.setItems(FXCollections.observableArrayList(bilgiService.findByFirmaIdAndUserId(firma.getId(), userId)));
            }
        }

    private void loadBelgeData() {
        belgeTable.setItems(FXCollections.observableArrayList(belgeService.findByFirmaId(firma.getId())));
    }

    private void handleSave(Runnable saver, String successMessage) {
        try {
            saver.run();
            loadAllData();
            showNotification("Başarılı", successMessage);
        } catch (Exception e) {
            showErrorAlert("Veritabanı Hatası", "İşlem gerçekleştirilemedi.", e.getMessage());
        }
    }

    @FXML
    private void handleNewEgitim() {
        if (mainApp.getCurrentUser() != null && mainApp.getCurrentUser().getRole().equals("personel")) {
            showUnauthorizedAlert();
            return;
        }
        Egitim tempEgitim = new Egitim();
        tempEgitim.setId(UUID.randomUUID().toString());
        tempEgitim.setFirmaId(firma.getId());
        boolean kaydetClicked = mainApp.showEgitimEditDialog(tempEgitim);
        if (kaydetClicked) {
            handleSave(() -> {
                try {
                    egitimService.save(tempEgitim);
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }, "Eğitim başarıyla eklendi.");
        }
    }

    @FXML
    private void handleEditEgitim() {
        if (mainApp.getCurrentUser() != null && mainApp.getCurrentUser().getRole().equals("personel")) {
            showUnauthorizedAlert();
            return;
        }
        Egitim selectedEgitim = egitimTable.getSelectionModel().getSelectedItem();
        if (selectedEgitim != null) {
            boolean kaydetClicked = mainApp.showEgitimEditDialog(selectedEgitim);
            if (kaydetClicked) {
                handleSave(() -> {
                    try {
                        egitimService.update(selectedEgitim);
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                }, "Eğitim bilgileri güncellendi.");
            }
        } else {
            showNoSelectionAlert();
        }
    }

    @FXML
    private void handleDeleteEgitim() {
        if (mainApp.getCurrentUser() == null && mainApp.getCurrentUser().getRole().equals("admin")) {
            showUnauthorizedAlert();
            return;
        }
        Egitim selectedEgitim = egitimTable.getSelectionModel().getSelectedItem();
        if (selectedEgitim != null) {
            if (showConfirmationAlert("Eğitimi Sil", "Bu eğitimi silmek istediğinizden emin misiniz?")) {
                egitimService.delete(selectedEgitim.getId());
                loadEgitimData();
                showNotification("Başarılı", "Eğitim kaydı silindi.");
            }
        } else {
            showNoSelectionAlert();
        }
    }

    @FXML
    private void handleNewBilgi() {
        if (mainApp.getCurrentUser() == null) {
            showUnauthorizedAlert();
            return;
        }

        Bilgi tempBilgi = new Bilgi();
        tempBilgi.setId(UUID.randomUUID().toString());
        tempBilgi.setFirmaId(firma.getId());
        tempBilgi.setUserId(mainApp.getCurrentUser().getId()); // Set the user ID

        boolean kaydetClicked = mainApp.showBilgiEditDialog(tempBilgi);
        if (kaydetClicked) {
            handleSave(() -> {
                try {
                    bilgiService.save(tempBilgi);
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }, "Bilgi başarıyla eklendi.");
        }
    }

    @FXML
    private void handleEditBilgi() {
        Bilgi selectedBilgi = bilgiTable.getSelectionModel().getSelectedItem();
        if (selectedBilgi != null) {
            if (!isUserAuthorizedForNote(selectedBilgi)) {
                showUnauthorizedAlert();
                return;
            }
            boolean kaydetClicked = mainApp.showBilgiEditDialog(selectedBilgi);
            if (kaydetClicked) {
                handleSave(() -> {
                    try {
                        bilgiService.update(selectedBilgi);
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                }, "Bilgi güncellendi.");
            }
        } else {
            showNoSelectionAlert();
        }
    }

    @FXML
    private void handleDeleteBilgi() {
        Bilgi selectedBilgi = bilgiTable.getSelectionModel().getSelectedItem();
        if (selectedBilgi != null) {
            if (!isUserAuthorizedForNote(selectedBilgi)) {
                showUnauthorizedAlert();
                return;
            }
            if (showConfirmationAlert("Bilgiyi Sil", "Bu bilgiyi silmek istediğinizden emin misiniz?")) {
                bilgiService.delete(selectedBilgi.getId());
                loadBilgiData();
                showNotification("Başarılı", "Bilgi kaydı silindi.");
            }
        } else {
            showNoSelectionAlert();
        }
    }

    @FXML
    private void handleNewBelge() {
        if (mainApp.getCurrentUser() != null && mainApp.getCurrentUser().getRole().equals("personel")) {
            showUnauthorizedAlert();
            return;
        }
        Belge tempBelge = new Belge();
        tempBelge.setId(UUID.randomUUID().toString());
        tempBelge.setFirmaId(firma.getId());
        boolean kaydetClicked = mainApp.showBelgeEditDialog(tempBelge);
        if (kaydetClicked) {
            handleSave(() -> {
                try {
                    belgeService.save(tempBelge);
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }, "Belge başarıyla eklendi.");
        }
    }

    @FXML
    private void handleEditBelge() {
        if (mainApp.getCurrentUser() != null && mainApp.getCurrentUser().getRole().equals("personel")) {
            showUnauthorizedAlert();
            return;
        }
        Belge selectedBelge = belgeTable.getSelectionModel().getSelectedItem();
        if (selectedBelge != null) {
            boolean kaydetClicked = mainApp.showBelgeEditDialog(selectedBelge);
            if (kaydetClicked) {
                handleSave(() -> {
                    try {
                        belgeService.update(selectedBelge);
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                }, "Belge bilgileri güncellendi.");
            }
        } else {
            showNoSelectionAlert();
        }
    }

    @FXML
    private void handleDeleteBelge() {
        if (mainApp.getCurrentUser() != null && mainApp.getCurrentUser().getRole().equals("personel")) {
            showUnauthorizedAlert();
            return;
        }
        Belge selectedBelge = belgeTable.getSelectionModel().getSelectedItem();
        if (selectedBelge != null) {
            if (showConfirmationAlert("Belgeyi Sil", "Bu belgeyi silmek istediğinizden emin misiniz?")) {
                belgeService.delete(selectedBelge.getId());
                loadBelgeData();
                showNotification("Başarılı", "Belge kaydı silindi.");
            }
        } else {
            showNoSelectionAlert();
        }
    }

    private boolean isUserAuthorizedForNote(Bilgi bilgi) {
        if (mainApp.getCurrentUser() == null) {
            return false;
        }
        if ("admin".equals(mainApp.getCurrentUser().getRole()) || "developer".equals(mainApp.getCurrentUser().getRole())) {
            return true;
        }
        return mainApp.getCurrentUser().getId().equals(bilgi.getUserId());
    }

    private void showNotification(String title, String text) {
        Platform.runLater(() -> {
            Notifications.create().title(title).text(text).position(Pos.BOTTOM_RIGHT).hideAfter(Duration.seconds(5)).showInformation();
        });
    }

    private void showNoSelectionAlert() {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.initOwner(mainApp.getPrimaryStage());
            alert.setTitle("Seçim Yapılmadı");
            alert.setHeaderText("Herhangi Bir Öğe Seçilmedi");
            alert.setContentText("Lütfen tablodan bir öğe seçin.");
            alert.showAndWait();
        });
    }
    
    @FXML
    private void handleDuzenle() {
        if (mainApp != null && firma != null) {
            boolean kaydetClicked = mainApp.showFirmaEditDialog(firma);
            if (kaydetClicked) {
                try {
                    firmaService.update(firma);
                    setFirma(firma);
                    showNotification("Başarılı", "Firma bilgileri güncellendi.");
                } catch (SQLException e) {
                    showErrorAlert("Veritabanı Hatası", "Firma bilgileri güncellenemedi.", e.getMessage());
                }
            }
        } else {
            System.out.println("mainApp or firma is null");
        }
    }

    private void showErrorAlert(String title, String header, String content) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.initOwner(mainApp.getPrimaryStage());
            alert.setTitle(title);
            alert.setHeaderText(header);
            alert.setContentText(content);
            alert.showAndWait();
        });
    }

    private boolean showConfirmationAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.initOwner(mainApp.getPrimaryStage());
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    @FXML
    private void handleGeri() {
        mainApp.showFirmaBulView();
    }

    @FXML
    private void handleGoToMainMenu() {
        mainApp.showWelcomeView();
    }

    @FXML
    private void handleExportReport() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Raporu Dışa Aktar");
        String safeFileName = firma.getFirmaAdi().replaceAll("[^a-zA-Z0-9.-]", "_") + "_Rapor";
        fileChooser.setInitialFileName(safeFileName);
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Excel Dosyası (*.xlsx)", "*.xlsx"),
                new FileChooser.ExtensionFilter("Metin Dosyası (*.txt)", "*.txt")
        );

        File file = fileChooser.showSaveDialog(mainApp.getPrimaryStage());

        if (file != null) {
            String extension = fileChooser.getSelectedExtensionFilter().getExtensions().get(0);
            try {
                if (extension.equals("*.xlsx")) {
                    byte[] excelData = raporService.generateExcelReport(firma, egitimTable.getItems(), bilgiTable.getItems(), belgeTable.getItems());
                    Files.write(file.toPath(), excelData);
                    showNotification("Başarılı", "Excel raporu başarıyla oluşturuldu.");
                } else if (extension.equals("*.txt")) {
                    String txtData = raporService.generateTxtReport(firma, egitimTable.getItems(), bilgiTable.getItems(), belgeTable.getItems());
                    Files.writeString(file.toPath(), txtData);
                    showNotification("Başarılı", "Metin raporu başarıyla oluşturuldu.");
                }
            } catch (IOException e) {
                showErrorAlert("Dosya Hatası", "Rapor oluşturulurken bir hata oluştu.", e.getMessage());
                e.printStackTrace();
            }
        }
    }
}

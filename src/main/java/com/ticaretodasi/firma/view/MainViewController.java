package com.ticaretodasi.firma.view;

import com.ticaretodasi.firma.MainApp;
import com.ticaretodasi.firma.model.Firma;
import com.ticaretodasi.firma.service.FirmaService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Callback;
import javafx.util.Duration;
import org.controlsfx.control.Notifications;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class MainViewController {

    @FXML
    private ListView<Firma> firmaListView;
    @FXML
    private Button newOrEditFirmaButton;
    @FXML
    private Button deleteFirmaButton;
    @FXML
    private Button findFirmaButton;
    @FXML
    private ImageView logoImageView;
    @FXML
    private Label welcomeMessageLabel;
    @FXML
    private Label announcementsLabel;

    private FirmaService firmaService;
    private ObservableList<Firma> firmaData = FXCollections.observableArrayList();
    private MainApp mainApp;

    public MainViewController() {
        this.firmaService = new FirmaService();
    }

    @FXML
    private void initialize() {
        System.out.println("MainViewController: initialize() called.");
        firmaListView.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);

        firmaListView.setCellFactory(param -> new FirmaListCell());

        loadFirmaData();

        firmaListView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                Firma selectedFirma = firmaListView.getSelectionModel().getSelectedItem();
                if (selectedFirma != null) {
                    mainApp.showFirmaDetayView(selectedFirma);
                }
            }
        });

        // Initialize welcome message and announcements
        if (welcomeMessageLabel != null) {
            welcomeMessageLabel.setText("Uygulamamıza hoş geldiniz. Güncel duyurular ve önemli bilgiler burada yer alacaktır.");
        }
        if (announcementsLabel != null) {
            announcementsLabel.setText("Yeni duyurular çok yakında burada olacak. Lütfen güncellemeler için takipte kalın.");
        }

        // Initialize button states based on user role
        // This part will be handled in setMainApp() after mainApp is set
        // as mainApp.getCurrentUser() is null during initialize()
    }

    public void setMainApp(MainApp mainApp) {
        this.mainApp = mainApp;

        // Update button states when mainApp is set (after login)
        if (mainApp.getCurrentUser() != null && mainApp.getCurrentUser().getRole().equals("personel")) {
            newOrEditFirmaButton.setDisable(true);
            deleteFirmaButton.setDisable(true);
        } else {
            newOrEditFirmaButton.setDisable(false);
            deleteFirmaButton.setDisable(false);
        }
    }

    public void setFirmaData(List<Firma> firmaList) {
        firmaData.clear();
        if (firmaList != null) {
            firmaData.addAll(firmaList);
        } else {
            loadFirmaData(); // Eğer liste null ise, tüm veriyi yeniden yükle
        }
        firmaListView.setItems(firmaData);
        firmaListView.refresh();
    }

    private void loadFirmaData() {
        firmaData.clear();
        firmaData.addAll(firmaService.findAll());
        firmaListView.setItems(firmaData);
    }

    @FXML
    private void handleNewOrEditFirma() {
        if (mainApp.getCurrentUser() != null && mainApp.getCurrentUser().getRole().equals("personel")) {
            showUnauthorizedAlert();
            return;
        }
        Firma selectedFirma = firmaListView.getSelectionModel().getSelectedItem();
        if (selectedFirma != null) {
            // Düzenleme
            boolean kaydetClicked = mainApp.showFirmaEditDialog(selectedFirma);
            if (kaydetClicked) {
                try {
                    firmaService.update(selectedFirma);
                    loadFirmaData();
                    showNotification("Başarılı", "Firma bilgileri güncellendi.");
                } catch (Exception e) {
                    showErrorAlert("Güncelleme Hatası", "Firma güncellenemedi.", "Veritabanı hatası: " + e.getMessage());
                }
            }
        } else {
            // Yeni firma
            Firma tempFirma = new Firma();
            tempFirma.setId(UUID.randomUUID().toString());
            boolean kaydetClicked = mainApp.showFirmaEditDialog(tempFirma);
            if (kaydetClicked) {
                try {
                    firmaService.save(tempFirma);
                    loadFirmaData();
                    showNotification("Başarılı", "Firma başarıyla eklendi.");
                } catch (Exception e) {
                    showErrorAlert("Kayıt Hatası", "Firma kaydedilemedi.", "Veritabanı hatası: " + e.getMessage());
                }
            }
        }
    }

    @FXML
    private void handleDeleteFirma() {
        if (mainApp.getCurrentUser() != null && mainApp.getCurrentUser().getRole().equals("personel")) {
            showUnauthorizedAlert();
            return;
        }
        Firma selectedFirma = firmaListView.getSelectionModel().getSelectedItem();
        if (selectedFirma != null) {
            if (showConfirmationAlert(selectedFirma)) {
                firmaService.delete(selectedFirma.getId());
                loadFirmaData();
                showNotification("Başarılı", "Firma silindi.");
            }
        } else {
            showNoOrMultiSelectionAlert("Silmek için bir firma seçmelisiniz.");
        }
    }

    @FXML
    private void handleGoToMainMenu() {
        mainApp.showWelcomeView();
    }

    @FXML
    private void handleFindFirma() {
        mainApp.showFirmaBulView();
    }

    @FXML
    private void handleLogout() {
        mainApp.showLoginView();
    }

    @FXML
    private void handleShowDuyurular() {
        System.out.println("MainViewController: handleShowDuyurular() called.");
        mainApp.showDuyurularView();
    }

    private void showNotification(String title, String text) {
        Platform.runLater(() -> {
            Notifications.create().title(title).text(text).position(Pos.BOTTOM_RIGHT).hideAfter(Duration.seconds(5)).showInformation();
        });
    }

    private void showNoOrMultiSelectionAlert(String content) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.initOwner(mainApp.getPrimaryStage());
        alert.setTitle("Geçersiz Seçim");
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void showErrorAlert(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.initOwner(mainApp.getPrimaryStage());
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private boolean showConfirmationAlert(Firma firma) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.initOwner(mainApp.getPrimaryStage());
        alert.setTitle("Firmayı Sil");
        alert.setHeaderText("Firmayı Sil");
        alert.setContentText(firma.getFirmaAdi() + " adlı firmayı ve ilişkili tüm verilerini silmek istediğinizden emin misiniz? Bu işlem geri alınamaz.");

        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    private void showUnauthorizedAlert() {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.initOwner(mainApp.getPrimaryStage());
        alert.setTitle("Yetkisiz İşlem");
        alert.setHeaderText("Yetkiniz Dışında Bir İşlem Denemesi");
        alert.setContentText("Yaptığınız işlem sorumluluğunuz kapsamında değil, üst birime danışınız.");
        alert.showAndWait();
    }

    // --- Inner Class for Custom ListCell ---
    static class FirmaListCell extends ListCell<Firma> {
        private final HBox content;
        private final ImageView logoImageView;
        private final VBox detailsVBox;
        private final Label firmaAdiLabel;
        private final Label uyeNoLabel;
        private final Label firmaNoLabel;
        private final Label sektorLabel;
        private final Label iletisimTelefonLabel;
        private final Label iletisimMailLabel;
        private final Label kurumsalTelefonLabel;
        private final Label kurumsalMailLabel;
        private final Label mersisNoLabel;
        private final Label vergiNoLabel;

        public FirmaListCell() {
            super();
            logoImageView = new ImageView();
            logoImageView.setFitHeight(80);
            logoImageView.setFitWidth(120);
            logoImageView.setPreserveRatio(true);

            firmaAdiLabel = new Label();
            firmaAdiLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
            
            uyeNoLabel = new Label();
            firmaNoLabel = new Label();
            sektorLabel = new Label();
            iletisimTelefonLabel = new Label();
            iletisimMailLabel = new Label();
            kurumsalTelefonLabel = new Label();
            kurumsalMailLabel = new Label();
            mersisNoLabel = new Label();
            vergiNoLabel = new Label();

            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(5);
            grid.add(new Label("Üye No:"), 0, 0);
            grid.add(uyeNoLabel, 1, 0);
            grid.add(new Label("Firma No:"), 0, 1);
            grid.add(firmaNoLabel, 1, 1);
            grid.add(new Label("Sektör:"), 0, 2);
            grid.add(sektorLabel, 1, 2);
            grid.add(new Label("İletişim Tel:"), 0, 3);
            grid.add(iletisimTelefonLabel, 1, 3);
            grid.add(new Label("Kurumsal Tel:"), 0, 4);
            grid.add(kurumsalTelefonLabel, 1, 4);
            grid.add(new Label("İletişim Mail:"), 0, 5);
            grid.add(iletisimMailLabel, 1, 5);
            grid.add(new Label("Kurumsal Mail:"), 0, 6);
            grid.add(kurumsalMailLabel, 1, 6);
            grid.add(new Label("Mersis No:"), 0, 7);
            grid.add(mersisNoLabel, 1, 7);
            grid.add(new Label("Vergi No:"), 0, 8);
            grid.add(vergiNoLabel, 1, 8);

            detailsVBox = new VBox(firmaAdiLabel, grid);
            detailsVBox.setSpacing(10);

            content = new HBox(logoImageView, detailsVBox);
            content.setPadding(new Insets(10, 10, 10, 10));
            content.setSpacing(20);
        }

        @Override
        protected void updateItem(Firma firma, boolean empty) {
            super.updateItem(firma, empty);
            if (empty || firma == null) {
                setGraphic(null);
            } else {
                firmaAdiLabel.setText(firma.getFirmaAdi());
                uyeNoLabel.setText(firma.getUyeNo());
                firmaNoLabel.setText(firma.getFirmaNo());
                sektorLabel.setText(firma.getSektor());
                iletisimTelefonLabel.setText(firma.getIletisimTelefonu());
                kurumsalTelefonLabel.setText(firma.getKurumsalTelefon());
                iletisimMailLabel.setText(firma.getIletisimMail());
                kurumsalMailLabel.setText(firma.getKurumsalMail());
                mersisNoLabel.setText(firma.getMersisNo());
                vergiNoLabel.setText(firma.getVergiNo());

                if (firma.getLogo() != null) {
                    logoImageView.setImage(firma.getLogo());
                } else {
                    logoImageView.setImage(null);
                }

                setGraphic(content);
            }
        }
    }
}
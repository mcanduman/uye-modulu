package com.ticaretodasi.firma.view;

import com.ticaretodasi.firma.MainApp;
import com.ticaretodasi.firma.model.Firma;
import com.ticaretodasi.firma.service.FirmaService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableCell;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.io.ByteArrayInputStream;
import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.Map;
import java.util.HashMap;
import javafx.scene.control.ButtonType;
import javafx.scene.Node;
import javafx.scene.input.KeyCode;
import org.controlsfx.control.Notifications;
import javafx.application.Platform;

public class FirmaBulViewController {

    @FXML
    private VBox rootPane;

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
    private TextField unvanField;
    @FXML
    private ComboBox<String> meslekKoluComboBox;
    @FXML
    private TableView<Firma> firmaTableView;
    @FXML
    private TableColumn<Firma, String> firmaAdiColumn;
    @FXML
    private TableColumn<Firma, String> uyeNoColumn;
    @FXML
    private TableColumn<Firma, String> firmaNoColumn;
    @FXML
    private TableColumn<Firma, String> iletisimNoColumn;
    @FXML
    private TableColumn<Firma, String> mailColumn;
    @FXML
    private TableColumn<Firma, Image> logoColumn;

    @FXML
    private Button editButton;
    @FXML
    private Button deleteButton; // Yeni eklenen sil butonu
    @FXML
    private Button searchButton;

    private MainApp mainApp;
    private FirmaService firmaService;
    private ObservableList<Firma> firmaData = FXCollections.observableArrayList();
    private List<Node> navigableFields; // Declare the list here
    private Map<String, Image> imageCache = new HashMap<>(); // Image cache

    public FirmaBulViewController() {
        this.firmaService = new FirmaService();
    }

    @FXML
    private void initialize() {
        firmaTableView.setItems(firmaData);

        firmaAdiColumn.setCellValueFactory(cellData -> cellData.getValue().firmaAdiProperty());
        uyeNoColumn.setCellValueFactory(cellData -> cellData.getValue().uyeNoProperty());
        firmaNoColumn.setCellValueFactory(cellData -> cellData.getValue().firmaNoProperty());
        iletisimNoColumn.setCellValueFactory(cellData -> cellData.getValue().iletisimTelefonuProperty());
        mailColumn.setCellValueFactory(cellData -> cellData.getValue().iletisimMailProperty());

        logoColumn.setCellValueFactory(cellData -> cellData.getValue().logoProperty());

        logoColumn.setCellFactory(param -> new TableCell<>() {
            private final ImageView imageView = new ImageView();

            @Override
            protected void updateItem(Image image, boolean empty) {
                super.updateItem(image, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                } else {
                    Firma firma = (Firma) getTableRow().getItem();
                    Image logoImage = null;
                    if (firma.getLogoData() != null && firma.getLogoData().length > 0) {
                        String imageKey = firma.getId(); // Use firm ID as cache key
                        if (imageCache.containsKey(imageKey)) {
                            logoImage = imageCache.get(imageKey);
                        } else {
                            try {
                                logoImage = new Image(new ByteArrayInputStream(firma.getLogoData()));
                                imageCache.put(imageKey, logoImage);
                            } catch (Exception e) {
                                System.err.println("Error loading image for firm " + firma.getId() + ": " + e.getMessage());
                                logoImage = null;
                            }
                        }
                    }

                    if (logoImage != null) {
                        imageView.setImage(logoImage);
                        imageView.setFitHeight(40);
                        imageView.setFitWidth(60);
                        imageView.setPreserveRatio(true);
                        setGraphic(imageView);
                    } else {
                        setGraphic(null);
                    }
                }
            }
        });

        meslekKoluComboBox.setItems(FXCollections.observableArrayList(MESLEK_KOLLARI));

        firmaTableView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) { // Double-click
                Firma selectedFirma = firmaTableView.getSelectionModel().getSelectedItem();
                if (selectedFirma != null) {
                    mainApp.showFirmaDetayView(selectedFirma);
                }
            }
        });

        editButton.setDisable(true); // Initially disable edit button
        deleteButton.setDisable(true); // Initially disable delete button
        firmaTableView.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    editButton.setDisable(newValue == null);
                    deleteButton.setDisable(newValue == null); // Disable delete button if no firm is selected
                });

        naceKoduField.textProperty().addListener((observable, oldValue, newValue) -> {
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

        // Initialize navigable fields list
        navigableFields = new ArrayList<>();
        navigableFields.add(unvanField);
        navigableFields.add(uyeNoField);
        navigableFields.add(firmaNoField);
        navigableFields.add(mersisNoField);
        navigableFields.add(vergiNoField);
        navigableFields.add(naceKoduField);
        navigableFields.add(meslekKoluComboBox);
        navigableFields.add(searchButton); // Add search button to navigable fields

        // Add key event handlers to each navigable field
        for (int i = 0; i < navigableFields.size(); i++) {
            final int currentIndex = i;
            Node field = navigableFields.get(i);
            field.setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.DOWN) {
                    if (currentIndex < navigableFields.size() - 1) {
                        navigableFields.get(currentIndex + 1).requestFocus();
                        event.consume(); // Consume the event to prevent further processing
                    } else if (currentIndex == navigableFields.size() - 1 && field == searchButton) {
                        // If on search button and DOWN is pressed, move to firmaTableView
                        firmaTableView.requestFocus();
                        event.consume();
                    }
                } else if (event.getCode() == KeyCode.UP) {
                    if (currentIndex > 0) {
                        navigableFields.get(currentIndex - 1).requestFocus();
                        event.consume(); // Consume the event
                    }
                } else if (event.getCode() == KeyCode.LEFT) {
                    if (field == meslekKoluComboBox) {
                        int selectedIndex = meslekKoluComboBox.getSelectionModel().getSelectedIndex();
                        if (selectedIndex > 0) {
                            meslekKoluComboBox.getSelectionModel().select(selectedIndex - 1);
                            event.consume();
                        }
                    }
                } else if (event.getCode() == KeyCode.RIGHT) {
                    if (field == meslekKoluComboBox) {
                        int selectedIndex = meslekKoluComboBox.getSelectionModel().getSelectedIndex();
                        if (selectedIndex < meslekKoluComboBox.getItems().size() - 1) {
                            meslekKoluComboBox.getSelectionModel().select(selectedIndex + 1);
                            event.consume();
                        }
                    }
                } else if (event.getCode() == KeyCode.ENTER) {
                    if (field == meslekKoluComboBox || field == searchButton) {
                        handleSearch();
                        event.consume();
                    }
                }
            });
        }

        // Handle UP arrow from firmaTableView to searchButton
        firmaTableView.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.UP) {
                if (firmaTableView.getSelectionModel().isEmpty() || firmaTableView.getSelectionModel().getSelectedIndex() == 0) {
                    searchButton.requestFocus();
                    event.consume();
                }
            } else if (event.getCode() == KeyCode.ENTER) { // Add Enter key handling for TableView
                Firma selectedFirma = firmaTableView.getSelectionModel().getSelectedItem();
                if (selectedFirma != null) {
                    mainApp.showFirmaDetayView(selectedFirma);
                    event.consume();
                }
            }
        });
    }

    public void setMainApp(MainApp mainApp) {
        this.mainApp = mainApp;
        // Check user role for delete button visibility
        if (mainApp.getCurrentUser() != null && ("admin".equals(mainApp.getCurrentUser().getRole()) || "developer".equals(mainApp.getCurrentUser().getRole()))) {
            deleteButton.setVisible(true);
            deleteButton.setManaged(true);
        } else {
            deleteButton.setVisible(false);
            deleteButton.setManaged(false);
        }
    }

    public void setFirmaData(List<Firma> firmaList) {
        System.out.println("FirmaBulViewController: setFirmaData called with " + (firmaList != null ? firmaList.size() : 0) + " items.");
        firmaData.setAll(firmaList);
        firmaTableView.refresh(); // Explicitly refresh the TableView
        firmaTableView.getSelectionModel().clearSelection(); // Clear any previous selection
        firmaTableView.scrollTo(0); // Scroll to the top
        firmaTableView.requestFocus(); // Request focus for keyboard navigation
    }

    public void setSearchCriteria(Firma searchCriteria) {
        unvanField.setText(searchCriteria.getFirmaAdi());
        uyeNoField.setText(searchCriteria.getUyeNo());
        firmaNoField.setText(searchCriteria.getFirmaNo());
        mersisNoField.setText(searchCriteria.getMersisNo());
        vergiNoField.setText(searchCriteria.getVergiNo());
        naceKoduField.setText(searchCriteria.getNaceKodu());
        meslekKoluComboBox.setValue(searchCriteria.getSektor());
    }

    @FXML
    private void handleSearch() {
        String uyeNo = uyeNoField.getText().trim();
        String firmaNo = firmaNoField.getText().trim();
        String mersisNo = mersisNoField.getText().trim();
        String vergiNo = vergiNoField.getText().trim();
        String naceKodu = naceKoduField.getText().trim();
        String meslekKolu = meslekKoluComboBox.getSelectionModel().getSelectedItem();
        String unvan = unvanField.getText().trim();

        // En az bir arama kriteri girilmiş mi kontrol et
        if (uyeNo.isEmpty() && firmaNo.isEmpty() && mersisNo.isEmpty() && vergiNo.isEmpty() && naceKodu.isEmpty() && (meslekKolu == null || meslekKolu.isEmpty()) && unvan.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Eksik Bilgi", "Arama Kriteri Gerekli", "Lütfen arama yapmak için en az bir alan doldurun veya bir meslek kolu seçin.");
            return;
        }

        List<Firma> foundFirmalar = firmaService.searchFirms(uyeNo, firmaNo, mersisNo, vergiNo, meslekKolu, naceKodu, unvan);

        Firma currentSearchCriteria = new Firma(null, unvan, meslekKolu, null, null, null, null, null, uyeNo, firmaNo, mersisNo, vergiNo, naceKodu, null, (Image) null, (byte[]) null);
        mainApp.setLastSearchCriteria(currentSearchCriteria);

        if (foundFirmalar.isEmpty()) {
            showAlert(Alert.AlertType.INFORMATION, "Firma Bulunamadı", null, "Belirtilen kriterlerle eşleşen bir firma bulunamadı.");
        } else {
            firmaData.setAll(foundFirmalar);
            firmaTableView.refresh(); // Explicitly refresh again
            firmaTableView.refresh(); // Explicitly refresh again
        }
    }

    @FXML
    private void handleEditFirma() {
        Firma selectedFirma = firmaTableView.getSelectionModel().getSelectedItem();
        if (selectedFirma != null) {
            mainApp.showFirmaEditDialog(selectedFirma);
        } else {
            showAlert(Alert.AlertType.WARNING, "Firma Seçilmedi", "Lütfen düzenlemek için bir firma seçin.", "");
        }
    }

    private void showAlert(Alert.AlertType alertType, String title, String header, String content) {
        if (alertType == Alert.AlertType.CONFIRMATION) {
            Alert alert = new Alert(alertType);
            alert.initOwner(mainApp.getPrimaryStage());
            alert.setTitle(title);
            alert.setHeaderText(header);
            alert.setContentText(content);
            alert.showAndWait();
        } else {
            // Use ControlsFX Notifications for non-confirmation alerts
            Platform.runLater(() -> {
                Notifications.create()
                        .title(title)
                        .text(content)
                        .position(Pos.TOP_RIGHT) // Or another suitable position
                        .hideAfter(Duration.seconds(5)) // Auto-hide after 5 seconds
                        .onAction(event -> { /* Optional: action when notification is clicked */ })
                        .show(); // Show without blocking
            });
        }
    }

    @FXML
    private void handleDeleteFirma() {
        Firma selectedFirma = firmaTableView.getSelectionModel().getSelectedItem();
        if (selectedFirma != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.initOwner(mainApp.getPrimaryStage());
            alert.setTitle("Firma Silme Onayı");
            alert.setHeaderText("Firmayı silmek istediğinizden emin misiniz?");
            alert.setContentText("Firma: " + selectedFirma.getFirmaAdi() + "\nBu işlem geri alınamaz.");

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                try {
                    firmaService.delete(selectedFirma.getId());
                    firmaData.remove(selectedFirma);
                    showAlert(Alert.AlertType.INFORMATION, "Başarılı", "Firma Silindi", selectedFirma.getFirmaAdi() + " başarıyla silindi.");
                } catch (Exception e) {
                    showAlert(Alert.AlertType.ERROR, "Hata", "Firma Silinemedi", "Firma silinirken bir hata oluştu: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        } else {
            showAlert(Alert.AlertType.WARNING, "Seçim Yok", "Firma Seçilmedi", "Lütfen silmek için bir firma seçin.");
        }
    }

    @FXML
    private void handleGoToMainMenu() {
        // Clear all text fields
        unvanField.clear();
        uyeNoField.clear();
        firmaNoField.clear();
        mersisNoField.clear();
        vergiNoField.clear();
        naceKoduField.clear();
        // Clear ComboBox selection
        meslekKoluComboBox.getSelectionModel().clearSelection();
        // Clear TableView data
        firmaData.clear();

        // Clear stored search results and criteria in MainApp
        mainApp.setLastSearchResult(null);
        mainApp.setLastSearchCriteria(null);

        mainApp.showWelcomeView();
    }

    public Node getFirmaBulViewRoot() {
        return rootPane;
    }
}
package com.ticaretodasi.firma.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Bilgi {
    private final StringProperty id;
    private final StringProperty firmaId;
    private final StringProperty bilgiTuru;
    private final StringProperty bilgiIcerigi;
    private final StringProperty userId;

    public Bilgi() {
        this.id = new SimpleStringProperty();
        this.firmaId = new SimpleStringProperty();
        this.bilgiTuru = new SimpleStringProperty();
        this.bilgiIcerigi = new SimpleStringProperty();
        this.userId = new SimpleStringProperty();
    }

    // Getters, Setters, and Property methods

    public String getId() { return id.get(); }
    public void setId(String id) { this.id.set(id); }
    public StringProperty idProperty() { return id; }

    public String getFirmaId() { return firmaId.get(); }
    public void setFirmaId(String firmaId) { this.firmaId.set(firmaId); }
    public StringProperty firmaIdProperty() { return firmaId; }

    public String getBilgiTuru() { return bilgiTuru.get(); }
    public void setBilgiTuru(String bilgiTuru) { this.bilgiTuru.set(bilgiTuru); }
    public StringProperty bilgiTuruProperty() { return bilgiTuru; }

    public String getBilgiIcerigi() { return bilgiIcerigi.get(); }
    public void setBilgiIcerigi(String bilgiIcerigi) { this.bilgiIcerigi.set(bilgiIcerigi); }
    public StringProperty bilgiIcerigiProperty() { return bilgiIcerigi; }

    public String getUserId() { return userId.get(); }
    public void setUserId(String userId) { this.userId.set(userId); }
    public StringProperty userIdProperty() { return userId; }
}
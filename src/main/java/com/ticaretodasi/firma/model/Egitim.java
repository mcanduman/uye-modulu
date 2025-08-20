package com.ticaretodasi.firma.model;

import javafx.beans.property.*;

import java.time.LocalDate;

public class Egitim {
    private final StringProperty id;
    private final StringProperty firmaId;
    private final StringProperty egitimAdi;
    private final ObjectProperty<LocalDate> egitimTarihi;
    private final StringProperty egitmen;

    public Egitim() {
        this.id = new SimpleStringProperty();
        this.firmaId = new SimpleStringProperty();
        this.egitimAdi = new SimpleStringProperty();
        this.egitimTarihi = new SimpleObjectProperty<>();
        this.egitmen = new SimpleStringProperty();
    }

    // Getters, Setters, and Property methods

    public String getId() { return id.get(); }
    public void setId(String id) { this.id.set(id); }
    public StringProperty idProperty() { return id; }

    public String getFirmaId() { return firmaId.get(); }
    public void setFirmaId(String firmaId) { this.firmaId.set(firmaId); }
    public StringProperty firmaIdProperty() { return firmaId; }

    public String getEgitimAdi() { return egitimAdi.get(); }
    public void setEgitimAdi(String egitimAdi) { this.egitimAdi.set(egitimAdi); }
    public StringProperty egitimAdiProperty() { return egitimAdi; }

    public LocalDate getEgitimTarihi() { return egitimTarihi.get(); }
    public void setEgitimTarihi(LocalDate egitimTarihi) { this.egitimTarihi.set(egitimTarihi); }
    public ObjectProperty<LocalDate> egitimTarihiProperty() { return egitimTarihi; }

    public String getEgitmen() { return egitmen.get(); }
    public void setEgitmen(String egitmen) { this.egitmen.set(egitmen); }
    public StringProperty egitmenProperty() { return egitmen; }
}
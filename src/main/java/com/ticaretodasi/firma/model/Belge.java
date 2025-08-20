package com.ticaretodasi.firma.model;

import javafx.beans.property.*;

import java.time.LocalDate;

public class Belge {
    private final StringProperty id;
    private final StringProperty firmaId;
    private final StringProperty belgeAdi;
    private final StringProperty belgeTuru;
    private final ObjectProperty<LocalDate> verilisTarihi;
    private final StringProperty dosyaAdi;
    private final ObjectProperty<byte[]> dosyaIcerik;

    public Belge() {
        this.id = new SimpleStringProperty();
        this.firmaId = new SimpleStringProperty();
        this.belgeAdi = new SimpleStringProperty();
        this.belgeTuru = new SimpleStringProperty();
        this.verilisTarihi = new SimpleObjectProperty<>();
        this.dosyaAdi = new SimpleStringProperty();
        this.dosyaIcerik = new SimpleObjectProperty<>();
    }

    // Getters, Setters, and Property methods

    public String getId() {return id.get(); }
    public void setId(String id) { this.id.set(id); }
    public StringProperty idProperty() { return id; }

    public String getFirmaId() { return firmaId.get(); }
    public void setFirmaId(String firmaId) { this.firmaId.set(firmaId); }
    public StringProperty firmaIdProperty() { return firmaId; }

    public String getBelgeAdi() { return belgeAdi.get(); }
    public void setBelgeAdi(String belgeAdi) { this.belgeAdi.set(belgeAdi); }
    public StringProperty belgeAdiProperty() { return belgeAdi; }

    public String getBelgeTuru() { return belgeTuru.get(); }
    public void setBelgeTuru(String belgeTuru) { this.belgeTuru.set(belgeTuru); }
    public StringProperty belgeTuruProperty() { return belgeTuru; }

    public LocalDate getVerilisTarihi() { return verilisTarihi.get(); }
    public void setVerilisTarihi(LocalDate verilisTarihi) { this.verilisTarihi.set(verilisTarihi); }
    public ObjectProperty<LocalDate> verilisTarihiProperty() { return verilisTarihi; }

    public String getDosyaAdi() { return dosyaAdi.get(); }
    public void setDosyaAdi(String dosyaAdi) { this.dosyaAdi.set(dosyaAdi); }
    public StringProperty dosyaAdiProperty() { return dosyaAdi; }

    public byte[] getDosyaIcerik() { return dosyaIcerik.get(); }
    public void setDosyaIcerik(byte[] dosyaIcerik) { this.dosyaIcerik.set(dosyaIcerik); }
    public ObjectProperty<byte[]> dosyaIcerikProperty() { return dosyaIcerik; }
}
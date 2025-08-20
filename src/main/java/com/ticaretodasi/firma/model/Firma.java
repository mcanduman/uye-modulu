package com.ticaretodasi.firma.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.image.Image;

public class Firma {
    private final StringProperty id;
    private final StringProperty firmaAdi;
    private final StringProperty sektor;
    private final StringProperty iletisimTelefonu;
    private final StringProperty kurumsalTelefon;
    private final StringProperty iletisimMail;
    private final StringProperty kurumsalMail;
    private final StringProperty adres;
    private final StringProperty uyeNo;
    private final StringProperty firmaNo;
    private final StringProperty mersisNo;
    private final StringProperty vergiNo;
    private final StringProperty naceKodu;
    private final StringProperty creationDate;
    private ObjectProperty<Image> logo;
    private byte[] logoData;

    public Firma() {
        this(null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null);
    }

    public Firma(String id, String firmaAdi, String sektor, String iletisimTelefonu, String kurumsalTelefon, String iletisimMail, String kurumsalMail, String adres, String uyeNo, String firmaNo, String mersisNo, String vergiNo, String naceKodu, String creationDate, Image logo, byte[] logoData) {
        this.id = new SimpleStringProperty(id);
        this.firmaAdi = new SimpleStringProperty(firmaAdi);
        this.sektor = new SimpleStringProperty(sektor);
        this.iletisimTelefonu = new SimpleStringProperty(iletisimTelefonu);
        this.kurumsalTelefon = new SimpleStringProperty(kurumsalTelefon);
        this.iletisimMail = new SimpleStringProperty(iletisimMail);
        this.kurumsalMail = new SimpleStringProperty(kurumsalMail);
        this.adres = new SimpleStringProperty(adres);
        this.uyeNo = new SimpleStringProperty(uyeNo);
        this.firmaNo = new SimpleStringProperty(firmaNo);
        this.mersisNo = new SimpleStringProperty(mersisNo);
        this.vergiNo = new SimpleStringProperty(vergiNo);
        this.naceKodu = new SimpleStringProperty(naceKodu);
        this.creationDate = new SimpleStringProperty(creationDate);
        this.logo = new SimpleObjectProperty<>(logo);
        this.logoData = logoData;
    }

    // Getters, Setters, and Property methods for all fields

    public String getId() { return id.get(); }
    public void setId(String id) { this.id.set(id); }
    public StringProperty idProperty() { return id; }

    public String getFirmaAdi() { return firmaAdi.get(); }
    public void setFirmaAdi(String firmaAdi) { this.firmaAdi.set(firmaAdi); }
    public StringProperty firmaAdiProperty() { return firmaAdi; }

    public String getSektor() { return sektor.get(); }
    public void setSektor(String sektor) { this.sektor.set(sektor); }
    public StringProperty sektorProperty() { return sektor; }

    public String getIletisimTelefonu() { return iletisimTelefonu.get(); }
    public void setIletisimTelefonu(String iletisimTelefonu) { this.iletisimTelefonu.set(iletisimTelefonu); }
    public StringProperty iletisimTelefonuProperty() { return iletisimTelefonu; }

    public String getKurumsalTelefon() { return kurumsalTelefon.get(); }
    public void setKurumsalTelefon(String kurumsalTelefon) { this.kurumsalTelefon.set(kurumsalTelefon); }
    public StringProperty kurumsalTelefonProperty() { return kurumsalTelefon; }

    public String getIletisimMail() { return iletisimMail.get(); }
    public void setIletisimMail(String iletisimMail) { this.iletisimMail.set(iletisimMail); }
    public StringProperty iletisimMailProperty() { return iletisimMail; }

    public String getKurumsalMail() { return kurumsalMail.get(); }
    public void setKurumsalMail(String kurumsalMail) { this.kurumsalMail.set(kurumsalMail); }
    public StringProperty kurumsalMailProperty() { return kurumsalMail; }

    public String getAdres() { return adres.get(); }
    public void setAdres(String adres) { this.adres.set(adres); }
    public StringProperty adresProperty() { return adres; }

    public String getUyeNo() { return uyeNo.get(); }
    public void setUyeNo(String uyeNo) { this.uyeNo.set(uyeNo); }
    public StringProperty uyeNoProperty() { return uyeNo; }

    public String getFirmaNo() { return firmaNo.get(); }
    public void setFirmaNo(String firmaNo) { this.firmaNo.set(firmaNo); }
    public StringProperty firmaNoProperty() { return firmaNo; }

    public String getMersisNo() { return mersisNo.get(); }
    public void setMersisNo(String mersisNo) { this.mersisNo.set(mersisNo); }
    public StringProperty mersisNoProperty() { return mersisNo; }

    public String getVergiNo() { return vergiNo.get(); }
    public void setVergiNo(String vergiNo) { this.vergiNo.set(vergiNo); }
    public StringProperty vergiNoProperty() { return vergiNo; }

    public String getNaceKodu() { return naceKodu.get(); }
    public void setNaceKodu(String naceKodu) { this.naceKodu.set(naceKodu); }
    public StringProperty naceKoduProperty() { return naceKodu; }

    public String getCreationDate() { return creationDate.get(); }
    public void setCreationDate(String creationDate) { this.creationDate.set(creationDate); }
    public StringProperty creationDateProperty() { return creationDate; }

    public Image getLogo() { return logo.get(); }
    public void setLogo(Image logo) { this.logo.set(logo); }
    public ObjectProperty<Image> logoProperty() { return logo; }

    public byte[] getLogoData() { return logoData; }
    public void setLogoData(byte[] logoData) { this.logoData = logoData; }
}
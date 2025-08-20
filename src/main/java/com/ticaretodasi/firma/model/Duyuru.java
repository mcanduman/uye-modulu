package com.ticaretodasi.firma.model;

import java.time.LocalDateTime;

public class Duyuru {
    private int id;
    private String baslik;
    private String icerik;
    private LocalDateTime tarih;
    private String yayinlayan; // Assuming this stores the username or full name of the publisher

    public Duyuru() {
    }

    public Duyuru(int id, String baslik, String icerik, LocalDateTime tarih, String yayinlayan) {
        this.id = id;
        this.baslik = baslik;
        this.icerik = icerik;
        this.tarih = tarih;
        this.yayinlayan = yayinlayan;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getBaslik() {
        return baslik;
    }

    public void setBaslik(String baslik) {
        this.baslik = baslik;
    }

    public String getIcerik() {
        return icerik;
    }

    public void setIcerik(String icerik) {
        this.icerik = icerik;
    }

    public LocalDateTime getTarih() {
        return tarih;
    }

    public void setTarih(LocalDateTime tarih) {
        this.tarih = tarih;
    }

    public String getYayinlayan() {
        return yayinlayan;
    }

    public void setYayinlayan(String yayinlayan) {
        this.yayinlayan = yayinlayan;
    }

    @Override
    public String toString() {
        return "Duyuru{" +
               "id=" + id +
               ", baslik='" + baslik + "'" +
               ", icerik='" + icerik + "'" +
               ", tarih=" + tarih +
               ", yayinlayan='" + yayinlayan + "'" +
               "}";
    }
}
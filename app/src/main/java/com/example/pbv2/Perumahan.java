package com.example.pbv2;

public class Perumahan {
    private String nama;
    private String kontak;
    private String lokasi;
    private String key; // Untuk menyimpan ID unik dari Firebase

    // Constructor kosong diperlukan oleh Firebase
    public Perumahan() {}

    public Perumahan(String nama, String kontak, String lokasi) {
        this.nama = nama;
        this.kontak = kontak;
        this.lokasi = lokasi;
    }

    // Getters
    public String getNama() { return nama; }
    public String getKontak() { return kontak; }
    public String getLokasi() { return lokasi; }
    public String getKey() { return key; }

    // Setters
    public void setNama(String nama) { this.nama = nama; }
    public void setKontak(String kontak) { this.kontak = kontak; }
    public void setLokasi(String lokasi) { this.lokasi = lokasi; }
    public void setKey(String key) { this.key = key; }
}
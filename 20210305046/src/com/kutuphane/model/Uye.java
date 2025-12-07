package com.kutuphane.model;

/**
 * Uye - Member class
 * Represents library members who can borrow books
 */
public class Uye {
    private int uyeID;
    private String adSoyad;
    private String telefon;
    
    public Uye(int uyeID, String adSoyad, String telefon) {
        this.uyeID = uyeID;
        this.adSoyad = adSoyad;
        this.telefon = telefon;
    }
    
    // Getters and Setters
    public int getUyeID() {
        return uyeID;
    }
    
    public void setUyeID(int uyeID) {
        this.uyeID = uyeID;
    }
    
    public String getAdSoyad() {
        return adSoyad;
    }
    
    public void setAdSoyad(String adSoyad) {
        this.adSoyad = adSoyad;
    }
    
    public String getTelefon() {
        return telefon;
    }
    
    public void setTelefon(String telefon) {
        this.telefon = telefon;
    }
    
    /**
     * Updates member information
     */
    public void uyeninBilgisiniGuncelle() {
        System.out.println("Üye bilgileri güncellendi: " + adSoyad);
    }
    
    @Override
    public String toString() {
        return "Üye ID: " + uyeID + " - " + adSoyad + " (Tel: " + telefon + ")";
    }
}

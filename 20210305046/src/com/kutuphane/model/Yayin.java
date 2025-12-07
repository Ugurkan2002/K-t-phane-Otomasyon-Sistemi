package com.kutuphane.model;

/**
 * Yayin - Abstract base class for publications
 * Implements Inheritance (NYP) - This is the parent class for Kitap and Dergi
 */
public abstract class Yayin {
    private String baslik;
    private int yayinYili;
    private String yazar;
    
    public Yayin(String baslik, int yayinYili, String yazar) {
        this.baslik = baslik;
        this.yayinYili = yayinYili;
        this.yazar = yazar;
    }
    
    // Getters and Setters
    public String getBaslik() {
        return baslik;
    }
    
    public void setBaslik(String baslik) {
        this.baslik = baslik;
    }
    
    public int getYayinYili() {
        return yayinYili;
    }
    
    public void setYayinYili(int yayinYili) {
        this.yayinYili = yayinYili;
    }
    
    public String getYazar() {
        return yazar;
    }
    
    public void setYazar(String yazar) {
        this.yazar = yazar;
    }
    
    /**
     * Abstract method to display publication information
     * Implements Polymorphism (NYP) - Overridden in child classes
     */
    public abstract void bilgileriGoster();
    
    @Override
    public String toString() {
        return baslik + " - " + yazar + " (" + yayinYili + ")";
    }
}

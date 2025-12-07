package com.kutuphane.model;

/**
 * Dergi - Magazine class extending Yayin
 * Implements Inheritance and Polymorphism (NYP)
 * Implements IOduncAlinabilir interface
 */
public class Dergi extends Yayin implements IOduncAlinabilir {
    private int sayiNo;
    private boolean oduncDurumu; // true = borrowed, false = available
    
    public Dergi(String baslik, int yayinYili, String yazar, int sayiNo) {
        super(baslik, yayinYili, yazar);
        this.sayiNo = sayiNo;
        this.oduncDurumu = false; // Initially available
    }
    
    // Getters and Setters
    public int getSayiNo() {
        return sayiNo;
    }
    
    public void setSayiNo(int sayiNo) {
        this.sayiNo = sayiNo;
    }
    
    public boolean isOduncDurumu() {
        return oduncDurumu;
    }
    
    public void setOduncDurumu(boolean oduncDurumu) {
        this.oduncDurumu = oduncDurumu;
    }
    
    /**
     * Override: Polymorphism implementation
     */
    @Override
    public void bilgileriGoster() {
        System.out.println("=== DERGİ BİLGİLERİ ===");
        System.out.println("Başlık: " + getBaslik());
        System.out.println("Yazar: " + getYazar());
        System.out.println("Yayın Yılı: " + getYayinYili());
        System.out.println("Sayı No: " + sayiNo);
        System.out.println("Durum: " + (oduncDurumu ? "Ödünç Verildi" : "Mevcut"));
    }
    
    /**
     * Interface implementation
     */
    @Override
    public boolean oduncAlinabilirMi() {
        return !oduncDurumu;
    }
    
    @Override
    public String toString() {
        return "Dergi: " + super.toString() + " [Sayı: " + sayiNo + "]";
    }
}

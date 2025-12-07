package com.kutuphane.model;

/**
 * Kitap - Book class extending Yayin
 * Implements Inheritance and Polymorphism (NYP)
 * Implements IOduncAlinabilir interface
 */
public class Kitap extends Yayin implements IOduncAlinabilir {
    private String isbn;
    private int sayfaSayisi;
    private boolean oduncDurumu; // true = borrowed, false = available
    
    public Kitap(String baslik, int yayinYili, String yazar, String isbn, int sayfaSayisi) {
        super(baslik, yayinYili, yazar);
        this.isbn = isbn;
        this.sayfaSayisi = sayfaSayisi;
        this.oduncDurumu = false; // Initially available
    }
    
    // Getters and Setters
    public String getIsbn() {
        return isbn;
    }
    
    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }
    
    public int getSayfaSayisi() {
        return sayfaSayisi;
    }
    
    public void setSayfaSayisi(int sayfaSayisi) {
        this.sayfaSayisi = sayfaSayisi;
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
        System.out.println("=== KİTAP BİLGİLERİ ===");
        System.out.println("Başlık: " + getBaslik());
        System.out.println("Yazar: " + getYazar());
        System.out.println("Yayın Yılı: " + getYayinYili());
        System.out.println("ISBN: " + isbn);
        System.out.println("Sayfa Sayısı: " + sayfaSayisi);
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
        return "Kitap: " + super.toString() + " [ISBN: " + isbn + "]";
    }
}

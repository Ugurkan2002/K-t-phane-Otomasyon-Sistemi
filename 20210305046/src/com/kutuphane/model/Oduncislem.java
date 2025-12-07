package com.kutuphane.model;

import java.util.Date;

/**
 * Oduncislem - Loan transaction class
 * Represents the relationship between Member and Publication for borrowing
 */
public class Oduncislem {
    private Uye uye;
    private Yayin yayin;
    private Date oduncTarihi;
    private Date iadeTarihi;
    
    public Oduncislem(Uye uye, Yayin yayin, Date oduncTarihi) {
        this.uye = uye;
        this.yayin = yayin;
        this.oduncTarihi = oduncTarihi;
        this.iadeTarihi = null;
    }
    
    // Getters and Setters
    public Uye getUye() {
        return uye;
    }
    
    public void setUye(Uye uye) {
        this.uye = uye;
    }
    
    public Yayin getYayin() {
        return yayin;
    }
    
    public void setYayin(Yayin yayin) {
        this.yayin = yayin;
    }
    
    public Date getOduncTarihi() {
        return oduncTarihi;
    }
    
    public void setOduncTarihi(Date oduncTarihi) {
        this.oduncTarihi = oduncTarihi;
    }
    
    public Date getIadeTarihi() {
        return iadeTarihi;
    }
    
    public void setIadeTarihi(Date iadeTarihi) {
        this.iadeTarihi = iadeTarihi;
    }
    
    /**
     * Records the loan transaction
     */
    public void islemKaydet() {
        System.out.println("Ödünç işlemi kaydedildi:");
        System.out.println("Üye: " + uye.getAdSoyad());
        System.out.println("Yayın: " + yayin.getBaslik());
        System.out.println("Tarih: " + oduncTarihi);
    }
    
    @Override
    public String toString() {
        String durum = (iadeTarihi == null) ? "Devam Ediyor" : "İade Edildi";
        return uye.getAdSoyad() + " - " + yayin.getBaslik() + " (" + durum + ")";
    }
}

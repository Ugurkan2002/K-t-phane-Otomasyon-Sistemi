package com.kutuphane.business;

import com.kutuphane.model.*;
import java.util.*;

/**
 * Kutuphane - Library management class
 * Implements Generic Collections (List, Map, HashMap)
 * This is the main business logic class
 */
public class Kutuphane {
    // Generic Collections usage
    private List<Yayin> envanter; // Inventory of all publications
    private Map<Integer, Uye> uyeler; // Members mapped by ID
    private List<Oduncislem> oduncIslemler; // All loan transactions
    
    public Kutuphane() {
        this.envanter = new ArrayList<>();
        this.uyeler = new HashMap<>();
        this.oduncIslemler = new ArrayList<>();
    }
    
    // Publication Management
    
    /**
     * Adds a publication to the library inventory
     */
    public void yayinEkle(Yayin yayin) {
        envanter.add(yayin);
        System.out.println("Yayın eklendi: " + yayin.getBaslik());
    }
    
    /**
     * Searches for publications by title
     * Uses Lambda Functions (Stream API)
     */
    public List<Yayin> yayinAra(String baslik) {
        List<Yayin> sonuclar = new ArrayList<>();
        
        // Lambda function usage for filtering
        envanter.stream()
                .filter(y -> y.getBaslik().toLowerCase().contains(baslik.toLowerCase()))
                .forEach(sonuclar::add);
        
        return sonuclar;
    }
    
    /**
     * Removes a publication from inventory
     */
    public boolean yayinSil(Yayin yayin) {
        return envanter.remove(yayin);
    }
    
    /**
     * Gets all publications
     */
    public List<Yayin> tumYayinlariGetir() {
        return new ArrayList<>(envanter);
    }
    
    /**
     * Gets only available books (using lambda)
     */
    public List<Kitap> musaitKitaplariGetir() {
        List<Kitap> musaitKitaplar = new ArrayList<>();
        envanter.stream()
                .filter(y -> y instanceof Kitap)
                .map(y -> (Kitap) y)
                .filter(Kitap::oduncAlinabilirMi)
                .forEach(musaitKitaplar::add);
        return musaitKitaplar;
    }
    
    /**
     * Gets only available magazines (using lambda)
     */
    public List<Dergi> musaitDergileriGetir() {
        List<Dergi> musaitDergiler = new ArrayList<>();
        envanter.stream()
                .filter(y -> y instanceof Dergi)
                .map(y -> (Dergi) y)
                .filter(Dergi::oduncAlinabilirMi)
                .forEach(musaitDergiler::add);
        return musaitDergiler;
    }
    
    // Member Management
    
    /**
     * Adds a new member
     */
    public void uyeEkle(Uye uye) {
        uyeler.put(uye.getUyeID(), uye);
        System.out.println("Üye eklendi: " + uye.getAdSoyad());
    }
    
    /**
     * Finds a member by ID
     */
    public Uye uyeBul(int uyeID) {
        return uyeler.get(uyeID);
    }
    
    /**
     * Removes a member
     */
    public boolean uyeSil(int uyeID) {
        return uyeler.remove(uyeID) != null;
    }
    
    /**
     * Gets all members
     */
    public List<Uye> tumUyeleriGetir() {
        return new ArrayList<>(uyeler.values());
    }
    
    // Loan Operations
    
    /**
     * Borrows a publication (book or magazine) to a member
     */
    public boolean oduncVer(Uye uye, Yayin yayin) {
        if (yayin instanceof IOduncAlinabilir) {
            IOduncAlinabilir oduncAlinabilir = (IOduncAlinabilir) yayin;
            if (oduncAlinabilir.oduncAlinabilirMi()) {
                if (yayin instanceof Kitap) {
                    ((Kitap) yayin).setOduncDurumu(true);
                } else if (yayin instanceof Dergi) {
                    ((Dergi) yayin).setOduncDurumu(true);
                }
                Oduncislem islem = new Oduncislem(uye, yayin, new Date());
                oduncIslemler.add(islem);
                islem.islemKaydet();
                return true;
            }
        }
        return false;
    }
    
    /**
     * Returns a borrowed publication (book or magazine)
     */
    public boolean iadeAl(Yayin yayin) {
        // Lambda function to find the active loan
        Optional<Oduncislem> activeIslem = oduncIslemler.stream()
                .filter(i -> i.getYayin().equals(yayin) && i.getIadeTarihi() == null)
                .findFirst();
        
        if (activeIslem.isPresent()) {
            activeIslem.get().setIadeTarihi(new Date());
            if (yayin instanceof Kitap) {
                ((Kitap) yayin).setOduncDurumu(false);
                System.out.println("Kitap iade edildi: " + yayin.getBaslik());
            } else if (yayin instanceof Dergi) {
                ((Dergi) yayin).setOduncDurumu(false);
                System.out.println("Dergi iade edildi: " + yayin.getBaslik());
            }
            return true;
        }
        return false;
    }
    
    /**
     * Gets all borrowed publications for a member
     */
    public List<Oduncislem> uyeninOduncKitaplariniGetir(Uye uye) {
        List<Oduncislem> uyeIslemleri = new ArrayList<>();
        
        // Lambda function usage
        oduncIslemler.stream()
                .filter(i -> i.getUye().equals(uye) && i.getIadeTarihi() == null)
                .forEach(uyeIslemleri::add);
        
        return uyeIslemleri;
    }
    
    /**
     * Gets all loan transactions
     */
    public List<Oduncislem> tumIslemleriGetir() {
        return new ArrayList<>(oduncIslemler);
    }
    
    /**
     * Gets inventory statistics
     */
    public String envanterIstatistikleri() {
        long kitapSayisi = envanter.stream()
                .filter(y -> y instanceof Kitap)
                .count();
        
        long dergiSayisi = envanter.stream()
                .filter(y -> y instanceof Dergi)
                .count();
        
        long oduncteKitapSayisi = envanter.stream()
                .filter(y -> y instanceof Kitap)
                .map(y -> (Kitap) y)
                .filter(k -> !k.oduncAlinabilirMi())
                .count();
        
        long oducnteDergiSayisi = envanter.stream()
                .filter(y -> y instanceof Dergi)
                .map(y -> (Dergi) y)
                .filter(d -> !d.oduncAlinabilirMi())
                .count();
        
        return String.format("Toplam Kitap: %d, Toplam Dergi: %d, Ödünçte Kitap: %d, Ödünçte Dergi: %d, Üye Sayısı: %d",
                kitapSayisi, dergiSayisi, oduncteKitapSayisi, oducnteDergiSayisi, uyeler.size());
    }
}

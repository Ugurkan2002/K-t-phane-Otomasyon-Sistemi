package com.kutuphane.data;

import com.kutuphane.model.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * DataManager - Data persistence layer
 * Handles saving and loading data to/from CSV files
 */
public class DataManager {
    private static final String DATA_DIR = "data";
    private static final String KITAP_FILE = DATA_DIR + "/kitaplar.csv";
    private static final String DERGI_FILE = DATA_DIR + "/dergiler.csv";
    private static final String UYE_FILE = DATA_DIR + "/uyeler.csv";
    private static final String ODUNC_FILE = DATA_DIR + "/oduncler.csv";
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
    
    public DataManager() {
        // Create data directory if it doesn't exist
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdir();
        }
    }
    
    // Save operations
    
    public void kitaplariKaydet(List<Yayin> envanter) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(KITAP_FILE))) {
            writer.println("baslik,yayinYili,yazar,isbn,sayfaSayisi,oduncDurumu");
            
            for (Yayin yayin : envanter) {
                if (yayin instanceof Kitap) {
                    Kitap kitap = (Kitap) yayin;
                    writer.printf("%s,%d,%s,%s,%d,%b%n",
                            kitap.getBaslik(),
                            kitap.getYayinYili(),
                            kitap.getYazar(),
                            kitap.getIsbn(),
                            kitap.getSayfaSayisi(),
                            kitap.isOduncDurumu());
                }
            }
        } catch (IOException e) {
            System.err.println("Kitaplar kaydedilemedi: " + e.getMessage());
        }
    }
    
    public void dergileriKaydet(List<Yayin> envanter) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(DERGI_FILE))) {
            writer.println("baslik,yayinYili,yazar,sayiNo,oduncDurumu");
            
            for (Yayin yayin : envanter) {
                if (yayin instanceof Dergi) {
                    Dergi dergi = (Dergi) yayin;
                    writer.printf("%s,%d,%s,%d,%b%n",
                            dergi.getBaslik(),
                            dergi.getYayinYili(),
                            dergi.getYazar(),
                            dergi.getSayiNo(),
                            dergi.isOduncDurumu());
                }
            }
        } catch (IOException e) {
            System.err.println("Dergiler kaydedilemedi: " + e.getMessage());
        }
    }
    
    public void uyeleriKaydet(List<Uye> uyeler) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(UYE_FILE))) {
            writer.println("uyeID,adSoyad,telefon");
            
            for (Uye uye : uyeler) {
                writer.printf("%d,%s,%s%n",
                        uye.getUyeID(),
                        uye.getAdSoyad(),
                        uye.getTelefon());
            }
        } catch (IOException e) {
            System.err.println("Üyeler kaydedilemedi: " + e.getMessage());
        }
    }
    
    public void oduncleriKaydet(List<Oduncislem> islemler) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(ODUNC_FILE))) {
            writer.println("uyeID,yayinBaslik,oduncTarihi,iadeTarihi");
            
            for (Oduncislem islem : islemler) {
                String iadeTarihiStr = islem.getIadeTarihi() != null ? 
                        dateFormat.format(islem.getIadeTarihi()) : "";
                
                writer.printf("%d,%s,%s,%s%n",
                        islem.getUye().getUyeID(),
                        islem.getYayin().getBaslik(),
                        dateFormat.format(islem.getOduncTarihi()),
                        iadeTarihiStr);
            }
        } catch (IOException e) {
            System.err.println("Ödünç işlemleri kaydedilemedi: " + e.getMessage());
        }
    }
    
    // Load operations
    
    public List<Kitap> kitaplariYukle() {
        List<Kitap> kitaplar = new ArrayList<>();
        File file = new File(KITAP_FILE);
        
        if (!file.exists()) {
            return kitaplar;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            reader.readLine(); // Skip header
            String line;
            
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 6) {
                    Kitap kitap = new Kitap(
                            parts[0], // baslik
                            Integer.parseInt(parts[1]), // yayinYili
                            parts[2], // yazar
                            parts[3], // isbn
                            Integer.parseInt(parts[4]) // sayfaSayisi
                    );
                    kitap.setOduncDurumu(Boolean.parseBoolean(parts[5]));
                    kitaplar.add(kitap);
                }
            }
        } catch (IOException e) {
            System.err.println("Kitaplar yüklenemedi: " + e.getMessage());
        }
        
        return kitaplar;
    }
    
    public List<Dergi> dergileriYukle() {
        List<Dergi> dergiler = new ArrayList<>();
        File file = new File(DERGI_FILE);
        
        if (!file.exists()) {
            return dergiler;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            reader.readLine(); // Skip header
            String line;
            
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 4) {
                    Dergi dergi = new Dergi(
                            parts[0], // baslik
                            Integer.parseInt(parts[1]), // yayinYili
                            parts[2], // yazar
                            Integer.parseInt(parts[3]) // sayiNo
                    );
                    // Load oduncDurumu if available (for backward compatibility)
                    if (parts.length == 5) {
                        dergi.setOduncDurumu(Boolean.parseBoolean(parts[4]));
                    }
                    dergiler.add(dergi);
                }
            }
        } catch (IOException e) {
            System.err.println("Dergiler yüklenemedi: " + e.getMessage());
        }
        
        return dergiler;
    }
    
    public List<Uye> uyeleriYukle() {
        List<Uye> uyeler = new ArrayList<>();
        File file = new File(UYE_FILE);
        
        if (!file.exists()) {
            return uyeler;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            reader.readLine(); // Skip header
            String line;
            
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3) {
                    Uye uye = new Uye(
                            Integer.parseInt(parts[0]), // uyeID
                            parts[1], // adSoyad
                            parts[2] // telefon
                    );
                    uyeler.add(uye);
                }
            }
        } catch (IOException e) {
            System.err.println("Üyeler yüklenemedi: " + e.getMessage());
        }
        
        return uyeler;
    }
}

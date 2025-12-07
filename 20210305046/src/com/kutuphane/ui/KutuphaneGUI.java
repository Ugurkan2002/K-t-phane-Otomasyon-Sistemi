package com.kutuphane.ui;

import com.kutuphane.business.Kutuphane;
import com.kutuphane.data.DataManager;
import com.kutuphane.model.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * KutuphaneGUI - Main GUI window for Library Automation System
 * User Interface Layer using Swing
 */
public class KutuphaneGUI extends JFrame {
    private Kutuphane kutuphane;
    private DataManager dataManager;
    private JTabbedPane tabbedPane;
    
    // Table models
    private DefaultTableModel kitapTableModel;
    private DefaultTableModel dergiTableModel;
    private DefaultTableModel uyeTableModel;
    private DefaultTableModel oduncTableModel;
    
    public KutuphaneGUI() {
        kutuphane = new Kutuphane();
        dataManager = new DataManager();
        
        // Load existing data
        loadData();
        
        // Setup main frame
        setTitle("Kütüphane Otomasyon Sistemi");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Create UI
        initComponents();
        
        // Add window listener for saving data on exit
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                saveData();
            }
        });
    }
    
    private void initComponents() {
        tabbedPane = new JTabbedPane();
        
        // Create tabs
        tabbedPane.addTab("Kitaplar", createKitapPanel());
        tabbedPane.addTab("Dergiler", createDergiPanel());
        tabbedPane.addTab("Üyeler", createUyePanel());
        tabbedPane.addTab("Ödünç İşlemleri", createOduncPanel());
        tabbedPane.addTab("İstatistikler", createIstatistikPanel());
        
        add(tabbedPane);
    }
    
    // ===== KITAP PANEL =====
    
    private JPanel createKitapPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Table - Sadece Başlık, Yazar, Durum
        String[] columns = {"Başlık", "Yazar", "Durum"};
        kitapTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(kitapTableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnEkle = new JButton("Kitap Ekle");
        JButton btnSil = new JButton("Kitap Sil");
        JButton btnAra = new JButton("Kitap Ara");
        JButton btnYenile = new JButton("Yenile");
        
        buttonPanel.add(btnEkle);
        buttonPanel.add(btnSil);
        buttonPanel.add(btnAra);
        buttonPanel.add(btnYenile);
        
        // Event handlers
        btnEkle.addActionListener(e -> kitapEkleDialog());
        btnSil.addActionListener(e -> kitapSil(table));
        btnAra.addActionListener(e -> kitapAraDialog());
        btnYenile.addActionListener(e -> kitapTablosunuGuncelle());
        
        panel.add(buttonPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        kitapTablosunuGuncelle();
        
        return panel;
    }
    
    private void kitapEkleDialog() {
        JTextField txtBaslik = new JTextField();
        JTextField txtYazar = new JTextField();
        JTextField txtYil = new JTextField();
        JTextField txtIsbn = new JTextField();
        JTextField txtSayfa = new JTextField();
        
        Object[] message = {
                "Başlık:", txtBaslik,
                "Yazar:", txtYazar,
                "Yayın Yılı:", txtYil,
                "ISBN:", txtIsbn,
                "Sayfa Sayısı:", txtSayfa
        };
        
        int option = JOptionPane.showConfirmDialog(this, message, "Yeni Kitap Ekle", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                Kitap kitap = new Kitap(
                        txtBaslik.getText(),
                        Integer.parseInt(txtYil.getText()),
                        txtYazar.getText(),
                        txtIsbn.getText(),
                        Integer.parseInt(txtSayfa.getText())
                );
                kutuphane.yayinEkle(kitap);
                kitapTablosunuGuncelle();
                JOptionPane.showMessageDialog(this, "Kitap başarıyla eklendi!");
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Lütfen geçerli sayısal değerler girin!", "Hata", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void kitapSil(JTable table) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow >= 0) {
            String baslik = (String) table.getValueAt(selectedRow, 0);
            List<Yayin> sonuc = kutuphane.yayinAra(baslik);
            if (!sonuc.isEmpty() && sonuc.get(0) instanceof Kitap) {
                kutuphane.yayinSil(sonuc.get(0));
                kitapTablosunuGuncelle();
                JOptionPane.showMessageDialog(this, "Kitap silindi!");
            }
        } else {
            JOptionPane.showMessageDialog(this, "Lütfen silinecek kitabı seçin!", "Uyarı", JOptionPane.WARNING_MESSAGE);
        }
    }
    
    private void kitapAraDialog() {
        String aranacak = JOptionPane.showInputDialog(this, "Kitap Başlığı:");
        if (aranacak != null && !aranacak.trim().isEmpty()) {
            List<Yayin> sonuclar = kutuphane.yayinAra(aranacak);
            
            kitapTableModel.setRowCount(0);
            for (Yayin yayin : sonuclar) {
                if (yayin instanceof Kitap) {
                    Kitap k = (Kitap) yayin;
                    kitapTableModel.addRow(new Object[]{
                            k.getBaslik(),
                            k.getYazar(),
                            k.isOduncDurumu() ? "Ödünçte" : "Mevcut"
                    });
                }
            }
            
            if (sonuclar.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Kitap bulunamadı!");
            }
        }
    }
    
    private void kitapTablosunuGuncelle() {
        kitapTableModel.setRowCount(0);
        for (Yayin yayin : kutuphane.tumYayinlariGetir()) {
            if (yayin instanceof Kitap) {
                Kitap k = (Kitap) yayin;
                kitapTableModel.addRow(new Object[]{
                        k.getBaslik(),
                        k.getYazar(),
                        k.isOduncDurumu() ? "Ödünçte" : "Mevcut"
                });
            }
        }
    }
    
    // ===== DERGİ PANEL =====
    
    private JPanel createDergiPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Table - Sadece Başlık, Yazar, Durum
        String[] columns = {"Başlık", "Yazar", "Durum"};
        dergiTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(dergiTableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnEkle = new JButton("Dergi Ekle");
        JButton btnSil = new JButton("Dergi Sil");
        JButton btnYenile = new JButton("Yenile");
        
        buttonPanel.add(btnEkle);
        buttonPanel.add(btnSil);
        buttonPanel.add(btnYenile);
        
        // Event handlers
        btnEkle.addActionListener(e -> dergiEkleDialog());
        btnSil.addActionListener(e -> dergiSil(table));
        btnYenile.addActionListener(e -> dergiTablosunuGuncelle());
        
        panel.add(buttonPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        dergiTablosunuGuncelle();
        
        return panel;
    }
    
    private void dergiEkleDialog() {
        JTextField txtBaslik = new JTextField();
        JTextField txtYazar = new JTextField();
        JTextField txtYil = new JTextField();
        JTextField txtSayiNo = new JTextField();
        
        Object[] message = {
                "Başlık:", txtBaslik,
                "Yazar:", txtYazar,
                "Yayın Yılı:", txtYil,
                "Sayı No:", txtSayiNo
        };
        
        int option = JOptionPane.showConfirmDialog(this, message, "Yeni Dergi Ekle", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                Dergi dergi = new Dergi(
                        txtBaslik.getText(),
                        Integer.parseInt(txtYil.getText()),
                        txtYazar.getText(),
                        Integer.parseInt(txtSayiNo.getText())
                );
                kutuphane.yayinEkle(dergi);
                dergiTablosunuGuncelle();
                JOptionPane.showMessageDialog(this, "Dergi başarıyla eklendi!");
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Lütfen geçerli sayısal değerler girin!", "Hata", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void dergiSil(JTable table) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow >= 0) {
            String baslik = (String) table.getValueAt(selectedRow, 0);
            List<Yayin> sonuc = kutuphane.yayinAra(baslik);
            if (!sonuc.isEmpty() && sonuc.get(0) instanceof Dergi) {
                kutuphane.yayinSil(sonuc.get(0));
                dergiTablosunuGuncelle();
                JOptionPane.showMessageDialog(this, "Dergi silindi!");
            }
        } else {
            JOptionPane.showMessageDialog(this, "Lütfen silinecek dergiyi seçin!", "Uyarı", JOptionPane.WARNING_MESSAGE);
        }
    }
    
    private void dergiTablosunuGuncelle() {
        dergiTableModel.setRowCount(0);
        for (Yayin yayin : kutuphane.tumYayinlariGetir()) {
            if (yayin instanceof Dergi) {
                Dergi d = (Dergi) yayin;
                dergiTableModel.addRow(new Object[]{
                        d.getBaslik(),
                        d.getYazar(),
                        d.isOduncDurumu() ? "Ödünçte" : "Mevcut"
                });
            }
        }
    }
    
    // ===== ÜYE PANEL =====
    
    private JPanel createUyePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Table
        String[] columns = {"Üye ID", "Ad Soyad", "Telefon"};
        uyeTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(uyeTableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnEkle = new JButton("Üye Ekle");
        JButton btnSil = new JButton("Üye Sil");
        JButton btnYenile = new JButton("Yenile");
        
        buttonPanel.add(btnEkle);
        buttonPanel.add(btnSil);
        buttonPanel.add(btnYenile);
        
        // Event handlers
        btnEkle.addActionListener(e -> uyeEkleDialog());
        btnSil.addActionListener(e -> uyeSil(table));
        btnYenile.addActionListener(e -> uyeTablosunuGuncelle());
        
        panel.add(buttonPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        uyeTablosunuGuncelle();
        
        return panel;
    }
    
    private void uyeEkleDialog() {
        JTextField txtID = new JTextField();
        JTextField txtAdSoyad = new JTextField();
        JTextField txtTelefon = new JTextField();
        
        Object[] message = {
                "Üye ID:", txtID,
                "Ad Soyad:", txtAdSoyad,
                "Telefon:", txtTelefon
        };
        
        int option = JOptionPane.showConfirmDialog(this, message, "Yeni Üye Ekle", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                Uye uye = new Uye(
                        Integer.parseInt(txtID.getText()),
                        txtAdSoyad.getText(),
                        txtTelefon.getText()
                );
                kutuphane.uyeEkle(uye);
                uyeTablosunuGuncelle();
                JOptionPane.showMessageDialog(this, "Üye başarıyla eklendi!");
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Lütfen geçerli bir Üye ID girin!", "Hata", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void uyeSil(JTable table) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow >= 0) {
            int uyeID = (int) table.getValueAt(selectedRow, 0);
            kutuphane.uyeSil(uyeID);
            uyeTablosunuGuncelle();
            JOptionPane.showMessageDialog(this, "Üye silindi!");
        } else {
            JOptionPane.showMessageDialog(this, "Lütfen silinecek üyeyi seçin!", "Uyarı", JOptionPane.WARNING_MESSAGE);
        }
    }
    
    private void uyeTablosunuGuncelle() {
        uyeTableModel.setRowCount(0);
        for (Uye uye : kutuphane.tumUyeleriGetir()) {
            uyeTableModel.addRow(new Object[]{
                    uye.getUyeID(),
                    uye.getAdSoyad(),
                    uye.getTelefon()
            });
        }
    }
    
    // ===== ÖDÜNÇ PANEL =====
    
    private JPanel createOduncPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Table
        String[] columns = {"Üye", "Kitap", "Durum"};
        oduncTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(oduncTableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnOduncVer = new JButton("Ödünç Ver");
        JButton btnIadeAl = new JButton("İade Al");
        JButton btnYenile = new JButton("Yenile");
        
        buttonPanel.add(btnOduncVer);
        buttonPanel.add(btnIadeAl);
        buttonPanel.add(btnYenile);
        
        // Event handlers
        btnOduncVer.addActionListener(e -> oduncVerDialog());
        btnIadeAl.addActionListener(e -> iadeAlDialog());
        btnYenile.addActionListener(e -> oduncTablosunuGuncelle());
        
        panel.add(buttonPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        oduncTablosunuGuncelle();
        
        return panel;
    }
    
    private void oduncVerDialog() {
        // Get available publications (books and magazines)
        List<Yayin> musaitYayinlar = new ArrayList<>();
        musaitYayinlar.addAll(kutuphane.musaitKitaplariGetir());
        musaitYayinlar.addAll(kutuphane.musaitDergileriGetir());
        
        if (musaitYayinlar.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Müsait yayın bulunmamaktadır!", "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Get members
        List<Uye> uyeler = kutuphane.tumUyeleriGetir();
        if (uyeler.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Kayıtlı üye bulunmamaktadır!", "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        JComboBox<Uye> cmbUye = new JComboBox<>(uyeler.toArray(new Uye[0]));
        JComboBox<Yayin> cmbYayin = new JComboBox<>(musaitYayinlar.toArray(new Yayin[0]));
        
        Object[] message = {
                "Üye:", cmbUye,
                "Yayın:", cmbYayin
        };
        
        int option = JOptionPane.showConfirmDialog(this, message, "Ödünç Ver", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            Uye uye = (Uye) cmbUye.getSelectedItem();
            Yayin yayin = (Yayin) cmbYayin.getSelectedItem();
            
            if (kutuphane.oduncVer(uye, yayin)) {
                oduncTablosunuGuncelle();
                kitapTablosunuGuncelle();
                dergiTablosunuGuncelle();
                JOptionPane.showMessageDialog(this, "Yayın ödünç verildi!");
            } else {
                JOptionPane.showMessageDialog(this, "Yayın ödünç verilemedi!", "Hata", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void iadeAlDialog() {
        // Get borrowed publications (books and magazines)
        List<Yayin> oduncteYayinlar = new ArrayList<>();
        
        oduncteYayinlar.addAll(
            kutuphane.tumYayinlariGetir().stream()
                .filter(y -> y instanceof Kitap)
                .map(y -> (Kitap) y)
                .filter(k -> !k.oduncAlinabilirMi())
                .collect(Collectors.toList())
        );
        
        oduncteYayinlar.addAll(
            kutuphane.tumYayinlariGetir().stream()
                .filter(y -> y instanceof Dergi)
                .map(y -> (Dergi) y)
                .filter(d -> !d.oduncAlinabilirMi())
                .collect(Collectors.toList())
        );
        
        if (oduncteYayinlar.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ödünçte yayın bulunmamaktadır!", "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        JComboBox<Yayin> cmbYayin = new JComboBox<>(oduncteYayinlar.toArray(new Yayin[0]));
        
        int option = JOptionPane.showConfirmDialog(this, cmbYayin, "İade Al", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            Yayin yayin = (Yayin) cmbYayin.getSelectedItem();
            
            if (kutuphane.iadeAl(yayin)) {
                oduncTablosunuGuncelle();
                kitapTablosunuGuncelle();
                dergiTablosunuGuncelle();
                JOptionPane.showMessageDialog(this, "Yayın iade alındı!");
            } else {
                JOptionPane.showMessageDialog(this, "Yayın iade alınamadı!", "Hata", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void oduncTablosunuGuncelle() {
        oduncTableModel.setRowCount(0);
        for (Oduncislem islem : kutuphane.tumIslemleriGetir()) {
            String durum = islem.getIadeTarihi() == null ? "Devam Ediyor" : "İade Edildi";
            oduncTableModel.addRow(new Object[]{
                    islem.getUye().getAdSoyad(),
                    islem.getYayin().getBaslik(),
                    durum
            });
        }
    }
    
    // ===== İSTATİSTİK PANEL =====
    
    private JPanel createIstatistikPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JTextArea textArea = new JTextArea();
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        
        JButton btnYenile = new JButton("Yenile");
        btnYenile.addActionListener(e -> {
            textArea.setText(kutuphane.envanterIstatistikleri());
        });
        
        panel.add(new JScrollPane(textArea), BorderLayout.CENTER);
        panel.add(btnYenile, BorderLayout.SOUTH);
        
        // Initial load
        textArea.setText(kutuphane.envanterIstatistikleri());
        
        return panel;
    }
    
    // ===== DATA OPERATIONS =====
    
    private void loadData() {
        // Load publications
        dataManager.kitaplariYukle().forEach(kutuphane::yayinEkle);
        dataManager.dergileriYukle().forEach(kutuphane::yayinEkle);
        
        // Load members
        dataManager.uyeleriYukle().forEach(kutuphane::uyeEkle);
    }
    
    private void saveData() {
        dataManager.kitaplariKaydet(kutuphane.tumYayinlariGetir());
        dataManager.dergileriKaydet(kutuphane.tumYayinlariGetir());
        dataManager.uyeleriKaydet(kutuphane.tumUyeleriGetir());
        dataManager.oduncleriKaydet(kutuphane.tumIslemleriGetir());
    }
}

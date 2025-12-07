package com.kutuphane;

import com.kutuphane.ui.KutuphaneGUI;
import javax.swing.*;

/**
 * Main - Application entry point
 * Launches the Library Automation System GUI
 */
public class Main {
    public static void main(String[] args) {
        // Set look and feel to system default
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Launch GUI on Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            KutuphaneGUI gui = new KutuphaneGUI();
            gui.setVisible(true);
        });
    }
}

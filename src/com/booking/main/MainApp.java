package com.booking.main;

import javax.swing.SwingUtilities;
import com.booking.view.DashboardXXI;

public class MainApp {
    public static void main(String[] args) {   
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                DashboardXXI tampilan = new DashboardXXI();
                tampilan.setVisible(true); 
            }
        });
    }
}
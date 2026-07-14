package com.booking.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import com.booking.controller.FilmController;
import com.booking.model.Film;
import com.booking.view.FormAdmin;

public class DashboardXXI extends JFrame {
    private static final long serialVersionUID = 1L;
    
    private JTable tabelFilm;
    private DefaultTableModel modelTabel;
    private JButton tombolPilihFilm;
    private JButton tombolBukaCafe;
    private JButton tombolAdmin; // Komponen tombol Admin baru

    public DashboardXXI() {
        // 1. Pengaturan Dasar Layar Aplikasi (Frame)
        setTitle("Cinema XXI - Now Showing");
        setSize(650, 400); // Ukuran sedikit dilebarkan agar muat 3 tombol dengan rapi
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); 
        setLayout(new BorderLayout());

        // 2. Membuat Header Atas (Biar Mirip XXI)
        JPanel panelHeader = new JPanel();
        panelHeader.setBackground(new Color(0, 43, 91));
        JLabel labelJudul = new JLabel("CINEMA XXI - NOW SHOWING");
        labelJudul.setForeground(Color.WHITE);
        labelJudul.setFont(new Font("Arial", Font.BOLD, 18));
        panelHeader.add(labelJudul);
        add(panelHeader, BorderLayout.NORTH);

        // 3. Membuat Tabel untuk Menampilkan Daftar Film
        String[] kolom = {"ID Film", "Judul Film", "Genre", "Harga Tiket"};
        modelTabel = new DefaultTableModel(kolom, 0);
        tabelFilm = new JTable(modelTabel);
        JScrollPane scrollPane = new JScrollPane(tabelFilm);
        add(scrollPane, BorderLayout.CENTER);

        // 4. Membuat Tombol di Bagian Bawah
        JPanel panelBawah = new JPanel();
        
        // Tombol Tiket Film (Bawaan Lama)
        tombolPilihFilm = new JButton("Pilih Film & Jam Tayang");
        tombolPilihFilm.setBackground(new Color(231, 171, 12)); 
        tombolPilihFilm.setForeground(Color.BLACK);
        tombolPilihFilm.setFont(new Font("Arial", Font.BOLD, 12));
        panelBawah.add(tombolPilihFilm);
        
        // Tombol Cafe (Kasir Makanan)
        tombolBukaCafe = new JButton("Pesan Makanan (XXI Café)");
        tombolBukaCafe.setBackground(new Color(34, 139, 34)); 
        tombolBukaCafe.setForeground(Color.WHITE);
        tombolBukaCafe.setFont(new Font("Arial", Font.BOLD, 12));
        panelBawah.add(tombolBukaCafe);
        
        // Tombol Menu Admin CRUD Baru
        tombolAdmin = new JButton("Menu Admin");
        tombolAdmin.setBackground(Color.DARK_GRAY);
        tombolAdmin.setForeground(Color.WHITE);
        tombolAdmin.setFont(new Font("Arial", Font.BOLD, 12));
        panelBawah.add(tombolAdmin);
        
        add(panelBawah, BorderLayout.SOUTH);

        // 5. Ambil data dari database dan masukkan ke tabel
        muatDataFilm();

        // 6. Aksi ketika tombol "Pilih Film" diklik
        tombolPilihFilm.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int barisTerpilih = tabelFilm.getSelectedRow();
                if (barisTerpilih != -1) {
                    String judulFilm = modelTabel.getValueAt(barisTerpilih, 1).toString();
                    
                    FormPemesanan layarKursi = new FormPemesanan(judulFilm);
                    layarKursi.setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(null, "Silakan pilih film terlebih dahulu di dalam tabel!");
                }
            }
        });

        // 7. Aksi ketika tombol "Pesan Makanan (XXI Café)" diklik
        tombolBukaCafe.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                FormCafe layarCafe = new FormCafe();
                layarCafe.setVisible(true);
            }
        });

     // 8. Aksi ketika tombol "Menu Admin" diklik (Sudah Diperbaiki Anti-Error)
        tombolAdmin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Membuka form admin CRUD
                FormAdmin layarAdmin = new FormAdmin();
                layarAdmin.setVisible(true);
                
                // Menggunakan windowDeactivated agar mendeteksi saat form admin ditutup/kehilangan fokus
                layarAdmin.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowDeactivated(java.awt.event.WindowEvent windowEvent) {
                        refreshTabelFilm(); // Otomatis refresh data film di dashboard utama
                    }
                });
            }
        });
    }

    private void muatDataFilm() {
        FilmController controller = new FilmController();
        ArrayList<Film> listFilm = controller.ambilSemuaFilm();

        for (Film f : listFilm) {
            Object[] dataBaris = {f.getIdFilm(), f.getJudul(), f.getGenre(), f.getHarga()};
            modelTabel.addRow(dataBaris);
        }
    }

    // Fungsi tambahan untuk membersihkan dan memuat ulang tabel secara dinamis
    public void refreshTabelFilm() {
        modelTabel.setRowCount(0); // Mengosongkan baris lama agar tidak double
        muatDataFilm();            // Memuat data terbaru dari MySQL
    }
}
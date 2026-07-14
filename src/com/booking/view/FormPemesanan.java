package com.booking.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import com.booking.controller.FilmController;

public class FormPemesanan extends JFrame {
    private static final long serialVersionUID = 1L;
    
    private String judulFilm;
    private JComboBox<String> comboJam;
    private JButton[][] tombolKursi;
    private FilmController controller;
    
    private int baris = 5; // Baris A sampai E
    private int kolom = 5; // Kolom 1 sampai 5
    private String kursiTerpilih = "";

    public FormPemesanan(String judulFilm) {
        this.judulFilm = judulFilm;
        this.controller = new FilmController();
        
        // 1. Pengaturan Frame
        setTitle("Cinema XXI - Pilih Kursi: " + judulFilm);
        setSize(550, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // 2. Header Atas (Informasi Film & Pilihan Jam Tayang)
        JPanel panelAtas = new JPanel(new GridLayout(2, 1, 5, 5));
        panelAtas.setBackground(new Color(0, 43, 91));
        
        JLabel labelFilm = new JLabel("Film: " + judulFilm, SwingConstants.CENTER);
        labelFilm.setForeground(Color.WHITE);
        labelFilm.setFont(new Font("Arial", Font.BOLD, 16));
        panelAtas.add(labelFilm);
        
        JPanel panelJam = new JPanel();
        panelJam.setOpaque(false);
        JLabel labelJam = new JLabel("Pilih Jam Tayang: ");
        labelJam.setForeground(Color.WHITE);
        
        String[] jamTayang = {"14:00", "16:30", "19:00", "21:15"};
        comboJam = new JComboBox<>(jamTayang);
        
        comboJam.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                kursiTerpilih = ""; 
                perbaruiStatusDenahKursi();
            }
        });
        
        panelJam.add(labelJam);
        panelJam.add(comboJam);
        panelAtas.add(panelJam);
        add(panelAtas, BorderLayout.NORTH);

        // 3. Area Layar Bioskop (Screen)
        JPanel panelTengah = new JPanel(new BorderLayout(10, 10));
        JLabel labelLayar = new JLabel("LAYAR BIOSKOP / SCREEN", SwingConstants.CENTER);
        labelLayar.setBackground(Color.LIGHT_GRAY);
        labelLayar.setOpaque(true);
        labelLayar.setFont(new Font("Arial", Font.BOLD, 12));
        panelTengah.add(labelLayar, BorderLayout.NORTH);

        // 4. Membuat Grid Matriks Kursi (Array 2D)
        JPanel panelKursi = new JPanel(new GridLayout(baris, kolom, 8, 8));
        tombolKursi = new JButton[baris][kolom];
        char hurufBaris = 'A';

        for (int i = 0; i < baris; i++) {
            for (int j = 0; j < kolom; j++) {
                String namaKursi = "" + hurufBaris + (j + 1);
                tombolKursi[i][j] = new JButton(namaKursi);
                
                tombolKursi[i][j].addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        JButton tombolKlik = (JButton) e.getSource();
                        
                        resetPilihanKursiHijau();
                        
                        tombolKlik.setBackground(new Color(40, 167, 69));
                        tombolKlik.setForeground(Color.WHITE);
                        kursiTerpilih = tombolKlik.getText();
                    }
                });

                panelKursi.add(tombolKursi[i][j]);
            }
            hurufBaris++;
        }
        panelTengah.add(panelKursi, BorderLayout.CENTER);
        add(panelTengah, BorderLayout.CENTER);

        perbaruiStatusDenahKursi();

        // 5. Tombol Konfirmasi Pembayaran & Cetak Struk Tiket Otomatis
        JButton tombolBayar = new JButton("Konfirmasi & Bayar Tiket");
        tombolBayar.setBackground(new Color(231, 171, 12)); // Emas XXI
        tombolBayar.setFont(new Font("Arial", Font.BOLD, 14));
        tombolBayar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (kursiTerpilih.equals("")) {
                    JOptionPane.showMessageDialog(null, "Silakan pilih kursi terlebih dahulu!");
                } else {
                    String jamAktif = comboJam.getSelectedItem().toString();
                    
                    boolean berhasil = controller.simpanPesanan(judulFilm, jamAktif, kursiTerpilih);
                    
                    if (berhasil) {
                        // Cari harga tiket dinamis dari database berdasarkan judul filmnya
                        double hargaTiket = 0;
                        for (com.booking.model.Film f : controller.ambilSemuaFilm()) {
                            if (f.getJudul().equals(judulFilm)) {
                                hargaTiket = f.getHarga();
                                break;
                            }
                        }

                        // --- PROSES MEMBUAT NOTA STRUK TIKET BIOSKOP ---
                        java.time.LocalDateTime waktuSekarang = java.time.LocalDateTime.now();
                        java.time.format.DateTimeFormatter formatWaktu = java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
                        
                        StringBuilder struk = new StringBuilder();
                        struk.append("=========================================\n");
                        struk.append("               CINEMA XXI TICKET         \n");
                        struk.append("=========================================\n");
                        struk.append(" Waktu Transaksi : " + waktuSekarang.format(formatWaktu) + "\n");
                        struk.append(" Studio          : Studio XXI-1\n");
                        struk.append("-----------------------------------------\n");
                        
                        // Format detail tiket agar rata kiri-kanan
                        struk.append(String.format(" %-15s : %s\n", "FILM", judulFilm));
                        struk.append(String.format(" %-15s : %s\n", "JAM TAYANG", jamAktif));
                        struk.append(String.format(" %-15s : %s\n", "NOMOR KURSI", kursiTerpilih));
                        
                        struk.append("-----------------------------------------\n");
                        struk.append(String.format(" TOTAL BAYAR     : Rp %,.0f\n", hargaTiket));
                        struk.append("=========================================\n");
                        struk.append("   Mohon Tiket Dibawa Saat Masuk Studio  \n");
                        struk.append("      Terima Kasih & Selamat Menonton    \n");
                        struk.append("=========================================\n");
                        
                        // Render struk ke dalam JTextArea (Style Font Mesin Kasir)
                        JTextArea areaStruk = new JTextArea(struk.toString());
                        areaStruk.setFont(new Font("Monospaced", Font.PLAIN, 12));
                        areaStruk.setEditable(false);
                        areaStruk.setBackground(null);
                        
                        // Munculkan struk tiket fisik elektrik ke hadapan user
                        JOptionPane.showMessageDialog(null, new JScrollPane(areaStruk), "Cetak Struk Tiket XXI Berhasil!", JOptionPane.INFORMATION_MESSAGE);
                        
                        dispose(); 
                    } else {
                        JOptionPane.showMessageDialog(null, "Gagal menyimpan transaksi ke database!");
                    }
                }
            }
        });
        add(tombolBayar, BorderLayout.SOUTH);
    }

    private void perbaruiStatusDenahKursi() {
        String jamAktif = comboJam.getSelectedItem().toString();
        char hurufBaris = 'A';

        for (int i = 0; i < baris; i++) {
            for (int j = 0; j < kolom; j++) {
                String namaKursi = "" + hurufBaris + (j + 1);
                
                boolean apakahTerisi = controller.apakahKursiTerisi(judulFilm, jamAktif, namaKursi);
                
                if (apakahTerisi) {
                    tombolKursi[i][j].setBackground(Color.RED); // Merah jika sudah dibooking
                    tombolKursi[i][j].setForeground(Color.WHITE);
                     tombolKursi[i][j].setEnabled(false); // Kunci tombolnya
                } else {
                    tombolKursi[i][j].setBackground(Color.WHITE); // Putih jika masih kosong
                    tombolKursi[i][j].setForeground(Color.BLACK);
                    tombolKursi[i][j].setEnabled(true); // Aktifkan tombolnya
                }
            }
            hurufBaris++;
        }
    }

    private void resetPilihanKursiHijau() {
        for (int i = 0; i < baris; i++) {
            for (int j = 0; j < kolom; j++) {
                if (tombolKursi[i][j].getBackground().equals(new Color(40, 167, 69))) {
                    tombolKursi[i][j].setBackground(Color.WHITE);
                    tombolKursi[i][j].setForeground(Color.BLACK);
                }
            }
        }
    }
}
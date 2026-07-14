package com.booking.view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import com.booking.controller.FilmController;
import com.booking.model.Cafe;

public class FormCafe extends JFrame {
    private JComboBox<String> cbMenu;
    private JTextField txtJumlah;
    private JLabel lblHargaSatuan, lblTotalHarga;
    private JButton btnHitung, btnBayar, btnKembali;
    
    private FilmController controller;
    private ArrayList<Cafe> daftarMenu;
    private Cafe menuTerpilih;

    public FormCafe() {
        controller = new FilmController();
        
        // Pengaturan Frame Utama
        setTitle("XXI Café - Pemesanan Makanan & Minuman");
        setSize(450, 350);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Komponen UI
        JLabel lblJudul = new JLabel("XXI CAFÉ SELECTION", JLabel.CENTER);
        lblJudul.setFont(new Font("Arial", Font.BOLD, 18));
        
        JLabel lblPilih = new JLabel("Pilih Menu:");
        cbMenu = new JComboBox<>();
        
        JLabel lblHargaText = new JLabel("Harga Satuan:");
        lblHargaSatuan = new JLabel("Rp 0");
        lblHargaSatuan.setFont(new Font("Arial", Font.BOLD, 13));
        
        JLabel lblJumlah = new JLabel("Jumlah Beli:");
        txtJumlah = new JTextField("1");
        
        JLabel lblTotalText = new JLabel("Total Bayar:");
        lblTotalHarga = new JLabel("Rp 0");
        lblTotalHarga.setFont(new Font("Arial", Font.BOLD, 16));
        lblTotalHarga.setForeground(Color.RED);

        btnHitung = new JButton("Hitung Total");
        btnBayar = new JButton("Pesan & Bayar");
        btnKembali = new JButton("Kembali");

        // Mengambil data menu dari database via Controller
        muatDataMenu();

        // --- Menyusun Komponen ke GridBagLayout ---
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(lblJudul, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1; add(lblPilih, gbc);
        gbc.gridx = 1; gbc.gridy = 1; add(cbMenu, gbc);

        gbc.gridx = 0; gbc.gridy = 2; add(lblHargaText, gbc);
        gbc.gridx = 1; gbc.gridy = 2; add(lblHargaSatuan, gbc);

        gbc.gridx = 0; gbc.gridy = 3; add(lblJumlah, gbc);
        gbc.gridx = 1; gbc.gridy = 3; add(txtJumlah, gbc);

        gbc.gridx = 0; gbc.gridy = 4; add(lblTotalText, gbc);
        gbc.gridx = 1; gbc.gridy = 4; add(lblTotalHarga, gbc);

        JPanel panelTombol = new JPanel(new GridLayout(1, 3, 5, 0));
        panelTombol.add(btnHitung);
        panelTombol.add(btnBayar);
        panelTombol.add(btnKembali);

        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        add(panelTombol, gbc);

        // --- LOGIKA EVENT LISTENER ---
        
        // 1. Event saat dropdown menu dipilih
        cbMenu.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int index = cbMenu.getSelectedIndex();
                if (index >= 0) {
                    menuTerpilih = daftarMenu.get(index);
                    lblHargaSatuan.setText("Rp " + String.format("%,.0f", menuTerpilih.getHarga()));
                    lblTotalHarga.setText("Rp 0"); // Reset total bayar
                }
            }
        });

        // 2. Event Tombol Hitung
        btnHitung.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                hitungTotal();
            }
        });

     // 3. Event Tombol Bayar & Cetak Struk Otomatis
        btnBayar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (menuTerpilih == null) {
                    JOptionPane.showMessageDialog(null, "Pilih menu terlebih dahulu!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                
                try {
                    // Hitung total harga otomatis
                    double total = hitungTotal(); 
                    if (total <= 0) return; 
                    
                    int jumlah = Integer.parseInt(txtJumlah.getText());
                    
                    // Simpan data ke database MySQL
                    boolean sukses = controller.simpanTransaksiCafe(menuTerpilih.getNamaMenu(), jumlah, total);
                    
                    if (sukses) {
                        // --- PROSES MEMBUAT STRUK KASIR ---
                        java.time.LocalDateTime waktuSekarang = java.time.LocalDateTime.now();
                        java.time.format.DateTimeFormatter formatWaktu = java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
                        
                        // Menyusun teks struk dengan format rapi (Monospaced)
                        StringBuilder struk = new StringBuilder();
                        struk.append("=========================================\n");
                        struk.append("               CINEMA XXI CAFE           \n");
                        struk.append("=========================================\n");
                        struk.append(" Waktu : " + waktuSekarang.format(formatWaktu) + "\n");
                        struk.append(" Kasir : Admin XXI\n");
                        struk.append("-----------------------------------------\n");
                        
                        // Mengatur space nama menu agar rapi ke kanan
                        String namaMenu = menuTerpilih.getNamaMenu();
                        if (namaMenu.length() > 20) {
                            namaMenu = namaMenu.substring(0, 17) + "...";
                        }
                        struk.append(String.format(" %-20s %2d x  Rp %,.0f\n", namaMenu, jumlah, menuTerpilih.getHarga()));
                        
                        struk.append("-----------------------------------------\n");
                        struk.append(String.format(" TOTAL BAYAR         : Rp %,.0f\n", total));
                        struk.append("=========================================\n");
                        struk.append("      Terima Kasih & Selamat Menikmati   \n");
                        struk.append("=========================================\n");
                        
                        // Menampilkan struk di dalam JTextArea khusus font kasir
                        JTextArea areaStruk = new JTextArea(struk.toString());
                        areaStruk.setFont(new Font("Monospaced", Font.PLAIN, 12)); // Font tegak lurus kasir
                        areaStruk.setEditable(false);
                        areaStruk.setBackground(null); // Menyamakan background dengan dialog
                        
                        // Munculkan struk ke layar pembeli
                        JOptionPane.showMessageDialog(null, new JScrollPane(areaStruk), "Cetak Struk Transaksi", JOptionPane.INFORMATION_MESSAGE);
                        
                        // Reset Form setelah sukses
                        txtJumlah.setText("1");
                        lblTotalHarga.setText("Rp 0");
                    } else {
                        JOptionPane.showMessageDialog(null, "Gagal memproses transaksi café.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null, "Jumlah beli harus berupa angka!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                }
            }
        });
        
        // 4. Tombol Kembali
        btnKembali.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose(); // Menutup halaman cafe
            }
        });
        
        // Trigger pilihan pertama secara otomatis saat pertama dibuka
        if (cbMenu.getItemCount() > 0) {
            cbMenu.setSelectedIndex(0);
        }
    }

    private void muatDataMenu() {
        daftarMenu = controller.ambilSemuaMenu();
        for (Cafe c : daftarMenu) {
            cbMenu.addItem(c.getNamaMenu() + " (" + c.getJenis() + ")");
        }
    }

    private double hitungTotal() {
        if (menuTerpilih == null) return 0;
        try {
            int jumlah = Integer.parseInt(txtJumlah.getText());
            if (jumlah <= 0) {
                JOptionPane.showMessageDialog(null, "Jumlah beli minimal 1!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return 0;
            }
            double total = menuTerpilih.getHarga() * jumlah;
            lblTotalHarga.setText("Rp " + String.format("%,.0f", total));
            return total;
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(null, "Jumlah beli harus berupa angka!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return 0;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new FormCafe().setVisible(true);
        });
    }
}
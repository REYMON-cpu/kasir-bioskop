package com.booking.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import com.booking.controller.FilmController;
import com.booking.model.Film;

public class FormAdmin extends JFrame {
    private JTextField txtJudul, txtGenre, txtHarga, txtId;
    private JTable tabelFilm;
    private DefaultTableModel modelTabel;
    private JButton btnTambah, btnEdit, btnHapus, btnClear;
    private FilmController controller;

    public FormAdmin() {
        controller = new FilmController();
        setTitle("Panel Admin - Kelola Data Film XXI");
        setSize(650, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Panel Input (Kiri)
        JPanel panelInput = new JPanel(new GridLayout(5, 2, 10, 10));
        panelInput.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        panelInput.add(new JLabel("ID Film (Auto):"));
        txtId = new JTextField();
        txtId.setEditable(false);
        panelInput.add(txtId);

        panelInput.add(new JLabel("Judul Film:"));
        txtJudul = new JTextField();
        panelInput.add(txtJudul);

        panelInput.add(new JLabel("Genre:"));
        txtGenre = new JTextField();
        panelInput.add(txtGenre);

        panelInput.add(new JLabel("Harga Tiket:"));
        txtHarga = new JTextField();
        panelInput.add(txtHarga);

        // Panel Tombol Aksi
        btnTambah = new JButton("Tambah");
        btnEdit = new JButton("Edit");
        btnHapus = new JButton("Hapus");
        btnClear = new JButton("Clear");
        
        JPanel panelTombol = new JPanel(new GridLayout(1, 4, 5, 5));
        panelTombol.add(btnTambah);
        panelTombol.add(btnEdit);
        panelTombol.add(btnHapus);
        panelTombol.add(btnClear);
        
        JPanel panelKiriKombinasi = new JPanel(new BorderLayout());
        panelKiriKombinasi.add(panelInput, BorderLayout.CENTER);
        panelKiriKombinasi.add(panelTombol, BorderLayout.SOUTH);
        add(panelKiriKombinasi, BorderLayout.WEST);

        // Panel Tabel (Kanan)
        String[] kolom = {"ID", "Judul", "Genre", "Harga"};
        modelTabel = new DefaultTableModel(kolom, 0);
        tabelFilm = new JTable(modelTabel);
        JScrollPane scrollPane = new JScrollPane(tabelFilm);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Daftar Film Saat Ini"));
        add(scrollPane, BorderLayout.CENTER);

        // Muat Data Awal ke Tabel
        refreshTabel();

        // --- LOGIKA EVENT ---

        // Klik Baris Tabel mengisi form otomatis
        tabelFilm.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int baris = tabelFilm.getSelectedRow();
                if (baris != -1) {
                    txtId.setText(modelTabel.getValueAt(baris, 0).toString());
                    txtJudul.setText(modelTabel.getValueAt(baris, 1).toString());
                    txtGenre.setText(modelTabel.getValueAt(baris, 2).toString());
                    txtHarga.setText(modelTabel.getValueAt(baris, 3).toString());
                }
            }
        });

        // Tombol Tambah
        btnTambah.addActionListener(e -> {
            if(txtJudul.getText().isEmpty() || txtGenre.getText().isEmpty() || txtHarga.getText().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Semua inputan wajib diisi!");
                return;
            }
            String judul = txtJudul.getText();
            String genre = txtGenre.getText();
            double harga = Double.parseDouble(txtHarga.getText());
            
            if (controller.tambahFilm(judul, genre, harga)) {
                JOptionPane.showMessageDialog(null, "Film Berhasil Ditambahkan!");
                refreshTabel();
                clearForm();
            }
        });

        // Tombol Edit
        btnEdit.addActionListener(e -> {
            if (txtId.getText().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Pilih film di tabel terlebih dahulu!");
                return;
            }
            int id = Integer.parseInt(txtId.getText());
            String judul = txtJudul.getText();
            String genre = txtGenre.getText();
            double harga = Double.parseDouble(txtHarga.getText());

            if (controller.ubahFilm(id, judul, genre, harga)) {
                JOptionPane.showMessageDialog(null, "Data Film Berhasil Diperbarui!");
                refreshTabel();
                clearForm();
            }
        });

        // Tombol Hapus
        btnHapus.addActionListener(e -> {
            if (txtId.getText().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Pilih film di tabel terlebih dahulu!");
                return;
            }
            int id = Integer.parseInt(txtId.getText());
            int konfirmasi = JOptionPane.showConfirmDialog(null, "Yakin ingin menghapus film ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            
            if (konfirmasi == JOptionPane.YES_OPTION) {
                if (controller.hapusFilm(id)) {
                    JOptionPane.showMessageDialog(null, "Film Berhasil Dihapus!");
                    refreshTabel();
                    clearForm();
                }
            }
        });

        // Tombol Clear
        btnClear.addActionListener(e -> clearForm());
    }

    private void refreshTabel() {
        modelTabel.setRowCount(0);
        ArrayList<Film> list = controller.ambilSemuaFilm();
        for (Film f : list) {
            Object[] data = {f.getIdFilm(), f.getJudul(), f.getGenre(), f.getHarga()};
            modelTabel.addRow(data);
        }
    }

    private void clearForm() {
        txtId.setText("");
        txtJudul.setText("");
        txtGenre.setText("");
        txtHarga.setText("");
        tabelFilm.clearSelection();
    }
}
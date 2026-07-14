package com.booking.controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import com.booking.model.Film;
import com.booking.model.Cafe;

public class FilmController {

    // 1. Fungsi mengambil semua data film untuk halaman utama
    public ArrayList<Film> ambilSemuaFilm() {
        ArrayList<Film> daftarFilm = new ArrayList<>();
        Connection conn = KoneksiDatabase.hubungkan();
        String query = "SELECT * FROM tabel_film";
        
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            
            while (rs.next()) {
                int id = rs.getInt("id_film");
                String judul = rs.getString("judul");
                String genre = rs.getString("genre");
                double harga = rs.getDouble("harga");
                
                Film film = new Film(id, judul, genre, harga);
                daftarFilm.add(film);
            }
            rs.close();
            stmt.close();
            conn.close();
        } catch (Exception e) {
            System.out.println("Gagal mengambil data film: " + e.getMessage());
        }
        return daftarFilm;
    }

    // 2. Fungsi untuk mengecek apakah kursi tertentu sudah dipesan BERDASARKAN TANGGAL HARI INI
    public boolean apakahKursiTerisi(String judul, String jam, String kursi) {
        boolean terisi = false;
        Connection conn = KoneksiDatabase.hubungkan();
        
        // Mengambil tanggal hari ini secara otomatis (Format: YYYY-MM-DD)
        java.time.LocalDate hariIni = java.time.LocalDate.now();
        
        // Query diperketat dengan validasi kolom tanggal_tayang
        String query = "SELECT * FROM tabel_pesanan WHERE judul_film = ? AND jam_tayang = ? AND nomor_kursi = ? AND tanggal_tayang = ?";
        
        try {
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, judul);
            ps.setString(2, jam);
            ps.setString(3, kursi);
            ps.setString(4, hariIni.toString()); // Mengisi parameter ke-4 dengan tanggal hari ini
            
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                terisi = true; // Data ditemukan pada tanggal hari ini, berarti sudah dipesan
            }
            rs.close();
            ps.close();
            conn.close();
        } catch (Exception e) {
            System.out.println("Error saat cek kursi: " + e.getMessage());
        }
        return terisi;
    }

    // 3. Fungsi untuk menyimpan data transaksi booking kursi baru + mencatat tanggal hari ini
    public boolean simpanPesanan(String judul, String jam, String kursi) {
        boolean sukses = false;
        Connection conn = KoneksiDatabase.hubungkan();
        
        // Mengambil tanggal hari ini secara otomatis (Format: YYYY-MM-DD)
        java.time.LocalDate hariIni = java.time.LocalDate.now();
        
        // Query ditambahkan kolom tanggal_tayang beserta parameternya (?)
        String query = "INSERT INTO tabel_pesanan (judul_film, jam_tayang, nomor_kursi, tanggal_tayang) VALUES (?, ?, ?, ?)";
        
        try {
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, judul);
            ps.setString(2, jam);
            ps.setString(3, kursi);
            ps.setString(4, hariIni.toString()); // Menyimpan tanggal transaksi hari ini ke MySQL
            
            int barisTersimpan = ps.executeUpdate();
            if (barisTersimpan > 0) {
                sukses = true;
            }
            ps.close();
            conn.close();
        } catch (Exception e) {
            System.out.println("Gagal menyimpan pesanan: " + e.getMessage());
        }
        return sukses;
    }

    // 4. Fungsi mengambil semua menu cafe dari database
    public ArrayList<Cafe> ambilSemuaMenu() {
        ArrayList<Cafe> daftarMenu = new ArrayList<>();
        Connection conn = KoneksiDatabase.hubungkan();
        String query = "SELECT * FROM tabel_cafe";
        
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            
            while (rs.next()) {
                int id = rs.getInt("id_menu");
                String nama = rs.getString("nama_menu");
                String jenis = rs.getString("jenis");
                double harga = rs.getDouble("harga");
                
                Cafe menu = new Cafe(id, nama, jenis, harga);
                daftarMenu.add(menu);
            }
            rs.close();
            stmt.close();
            conn.close();
        } catch (Exception e) {
            System.out.println("Gagal mengambil data cafe: " + e.getMessage());
        }
        return daftarMenu;
    }

    // 5. Fungsi untuk menyimpan transaksi pembelian cafe
    public boolean simpanTransaksiCafe(String namaMenu, int jumlah, double totalHarga) {
        boolean sukses = false;
        Connection conn = KoneksiDatabase.hubungkan();
        java.time.LocalDate hariIni = java.time.LocalDate.now();
        
        String query = "INSERT INTO tabel_transaksi_cafe (nama_menu, jumlah, total_harga, tanggal_transaksi) VALUES (?, ?, ?, ?)";
        
        try {
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, namaMenu);
            ps.setInt(2, jumlah);
            ps.setDouble(3, totalHarga); // Menggunakan setDouble agar angka rupiah besar tersimpan akurat
            ps.setString(4, hariIni.toString());
            
            int barisTersimpan = ps.executeUpdate();
            if (barisTersimpan > 0) {
                sukses = true;
            }
            ps.close();
            conn.close();
        } catch (Exception e) {
            System.out.println("Gagal menyimpan transaksi cafe: " + e.getMessage());
        }
        return sukses;
    }
    
 // 6. Fungsi Tambah Film Baru (Create)
    public boolean tambahFilm(String judul, String genre, double harga) {
        boolean sukses = false;
        Connection conn = KoneksiDatabase.hubungkan();
        String query = "INSERT INTO tabel_film (judul, genre, harga) VALUES (?, ?, ?)";
        
        try {
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, judul);
            ps.setString(2, genre);
            ps.setDouble(3, harga);
            
            int hasil = ps.executeUpdate();
            if (hasil > 0) sukses = true;
            
            ps.close();
            conn.close();
        } catch (Exception e) {
            System.out.println("Gagal tambah film: " + e.getMessage());
        }
        return sukses;
    }

    // 7. Fungsi Ubah/Edit Data Film (Update)
    public boolean ubahFilm(int idFilm, String judul, String genre, double harga) {
        boolean sukses = false;
        Connection conn = KoneksiDatabase.hubungkan();
        String query = "UPDATE tabel_film SET judul = ?, genre = ?, harga = ? WHERE id_film = ?";
        
        try {
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, judul);
            ps.setString(2, genre);
            ps.setDouble(3, harga);
            ps.setInt(4, idFilm);
            
            int hasil = ps.executeUpdate();
            if (hasil > 0) sukses = true;
            
            ps.close();
            conn.close();
        } catch (Exception e) {
            System.out.println("Gagal ubah film: " + e.getMessage());
        }
        return sukses;
    }

    // 8. Fungsi Hapus Film (Delete)
    public boolean hapusFilm(int idFilm) {
        boolean sukses = false;
        Connection conn = KoneksiDatabase.hubungkan();
        String query = "DELETE FROM tabel_film WHERE id_film = ?";
        
        try {
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setInt(1, idFilm);
            
            int hasil = ps.executeUpdate();
            if (hasil > 0) sukses = true;
            
            ps.close();
            conn.close();
        } catch (Exception e) {
            System.out.println("Gagal hapus film: " + e.getMessage());
        }
        return sukses;
    }
}
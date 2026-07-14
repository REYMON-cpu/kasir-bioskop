package com.booking.controller;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class KoneksiDatabase {
    private static final String URL = "jdbc:mysql://localhost:3306/db_bioskop";
    private static final String USER = "root";
    private static final String PASSWORD = ""; 

    public static Connection hubungkan() {
        Connection koneksi = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            koneksi = DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            System.out.println("Error: Driver MySQL tidak ditemukan!");
        } catch (SQLException e) {
            System.out.println("Error: Gagal konek. Pastikan XAMPP nyala & db_bioskop sudah dibuat!");
        }
        return koneksi;
    }
} 
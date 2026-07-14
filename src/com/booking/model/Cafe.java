package com.booking.model;

public class Cafe {
    private int idMenu;
    private String namaMenu;
    private String jenis;
    private double harga;

    // Constructor
    public Cafe(int idMenu, String namaMenu, String jenis, double harga) {
        this.idMenu = idMenu;
        this.namaMenu = namaMenu;
        this.jenis = jenis;
        this.harga = harga;
    }

    // Getter dan Setter
    public int getIdMenu() { return idMenu; }
    public String getNamaMenu() { return namaMenu; }
    public String getJenis() { return jenis; }
    public double getHarga() { return harga; }
}
package com.booking.model;

public class Film {
    private int idFilm;
    private String judul;
    private String genre;
    private double harga;

    public Film(int idFilm, String judul, String genre, double harga) {
        this.idFilm = idFilm;
        this.judul = judul;
        this.genre = genre;
        this.harga = harga;
    }

    public int getIdFilm() { return idFilm; }
    public void setIdFilm(int idFilm) { this.idFilm = idFilm; }

    public String getJudul() { return judul; }
    public void setJudul(String judul) { this.judul = judul; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public double getHarga() { return harga; }
    public void setHarga(double harga) { this.harga = harga; }
}
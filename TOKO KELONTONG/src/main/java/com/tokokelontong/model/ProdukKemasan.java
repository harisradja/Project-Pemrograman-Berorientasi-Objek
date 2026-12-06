package com.tokokelontong.model;

import java.time.LocalDate;

/**
 * Produk kemasan yang dijual per satuan (pcs) dan memiliki tanggal kedaluwarsa.
 */
public class ProdukKemasan extends Produk {
    private final LocalDate tanggalKedaluwarsa;

    public ProdukKemasan(String kodeBarang, String nama, String kategori, int harga, int stok, int stokMinimum, LocalDate tanggalKedaluwarsa) {
        super(kodeBarang, nama, kategori, harga, stok, stokMinimum);
        if (tanggalKedaluwarsa == null) {
            throw new IllegalArgumentException("Tanggal kedaluwarsa wajib diisi untuk produk kemasan");
        }
        this.tanggalKedaluwarsa = tanggalKedaluwarsa;
    }

    @Override
    public int hitungHarga(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah beli harus > 0");
        }
        return getHarga() * jumlah;
    }

    @Override
    public String satuan() {
        return "pcs";
    }

    public boolean mendekatiKedaluwarsa(LocalDate hariIni) {
        // Peringatan jika sudah kedaluwarsa atau <= 7 hari lagi
        return !tanggalKedaluwarsa.isAfter(hariIni.plusDays(7));
    }

    @Override
    public boolean perluPeringatan(LocalDate hariIni) {
        return super.perluPeringatan(hariIni) || mendekatiKedaluwarsa(hariIni);
    }

    public LocalDate getTanggalKedaluwarsa() {
        return tanggalKedaluwarsa;
    }
}

package com.tokokelontong.model;

import java.time.LocalDate;
import java.util.Objects;

public class ProdukKemasan extends Produk {
    private final LocalDate tanggalKedaluwarsa;

    public ProdukKemasan(String kodeBarang, String nama, String kategori, int harga, int stok, int stokMinimum,
                         LocalDate tanggalKedaluwarsa) {
        super(kodeBarang, nama, kategori, harga, stok, stokMinimum);
        this.tanggalKedaluwarsa = Objects.requireNonNull(tanggalKedaluwarsa, "Tanggal kedaluwarsa tidak boleh null.");
    }

    @Override
    public int hitungHarga(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pembelian harus lebih dari 0.");
        }
        return getHarga() * jumlah;
    }

    @Override
    public String satuan() {
        return "pcs";
    }

    public boolean mendekatiKedaluwarsa(LocalDate hariIni) {
        Objects.requireNonNull(hariIni, "Tanggal acuan tidak boleh null.");
        // Peringatan jika sudah kedaluwarsa atau kurang dari/sama dengan 7 hari lagi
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

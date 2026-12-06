package com.tokokelontong.model;

import com.tokokelontong.exception.StokTidakCukupException;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Objects;

/**
 * Kelas abstrak induk untuk produk yang dijual di toko kelontong.
 * Mengimplementasikan {@link #equals(Object)} dan {@link #hashCode()} berbasis {@code kodeBarang}
 * agar aman digunakan sebagai kunci {@code Map} atau elemen {@code Set}.
 */
public abstract class Produk {
    private final String kodeBarang;
    private final String nama;
    private final String kategori;
    private int harga;
    private int stok;
    private final int stokMinimum;

    public Produk(String kodeBarang, String nama, String kategori, int harga, int stok, int stokMinimum) {
        if (kodeBarang == null || kodeBarang.isBlank()) {
            throw new IllegalArgumentException("Kode barang tidak boleh kosong.");
        }
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama produk tidak boleh kosong.");
        }
        if (kategori == null || kategori.isBlank()) {
            throw new IllegalArgumentException("Kategori produk tidak boleh kosong.");
        }
        if (harga <= 0) {
            throw new IllegalArgumentException("Harga produk harus lebih dari 0.");
        }
        if (stok < 0) {
            throw new IllegalArgumentException("Stok awal tidak boleh negatif.");
        }
        if (stokMinimum < 0) {
            throw new IllegalArgumentException("Stok minimum tidak boleh negatif.");
        }
        this.kodeBarang = kodeBarang.trim().toUpperCase(Locale.ROOT);
        this.nama = nama.trim();
        this.kategori = kategori.trim();
        this.harga = harga;
        this.stok = stok;
        this.stokMinimum = stokMinimum;
    }

    public boolean isTersedia(int jumlah) {
        return jumlah > 0 && stok >= jumlah;
    }

    /**
     * Mengurangi stok produk sesuai jumlah pembelian.
     *
     * @throws IllegalArgumentException jika jumlah {@code <= 0}
     * @throws StokTidakCukupException  jika stok tersedia lebih kecil dari jumlah diminta
     */
    public void kurangiStok(int jumlah) throws StokTidakCukupException {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pengurangan stok harus lebih dari 0.");
        }
        if (stok < jumlah) {
            throw new StokTidakCukupException(kodeBarang, jumlah, stok);
        }
        stok -= jumlah;
    }

    /**
     * Menambah stok produk (stok masuk).
     *
     * @throws IllegalArgumentException jika jumlah {@code <= 0}
     */
    public void tambahStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah stok masuk harus lebih dari 0.");
        }
        stok += jumlah;
    }

    public boolean perluPeringatan(LocalDate hariIni) {
        return stok <= stokMinimum;
    }

    public abstract int hitungHarga(int jumlah);

    public abstract String satuan();

    public String getKodeBarang() {
        return kodeBarang;
    }

    public String getNama() {
        return nama;
    }

    public String getKategori() {
        return kategori;
    }

    public int getHarga() {
        return harga;
    }

    public void setHarga(int harga) {
        if (harga <= 0) {
            throw new IllegalArgumentException("Harga baru harus lebih dari 0.");
        }
        this.harga = harga;
    }

    public int getStok() {
        return stok;
    }

    public int getStokMinimum() {
        return stokMinimum;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Produk other)) {
            return false;
        }
        return kodeBarang.equals(other.kodeBarang);
    }

    @Override
    public int hashCode() {
        return Objects.hash(kodeBarang);
    }
}

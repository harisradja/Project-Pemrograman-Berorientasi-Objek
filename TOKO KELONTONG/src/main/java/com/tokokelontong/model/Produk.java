package com.tokokelontong.model;

import com.tokokelontong.exception.StokTidakCukupException;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Kelas abstrak induk untuk seluruh jenis produk yang dijual di toko kelontong.
 */
public abstract class Produk {
    private final String kodeBarang;
    private final String nama;
    private final String kategori;
    private int harga;
    private int stok;
    private final int stokMinimum;

    protected Produk(String kodeBarang, String nama, String kategori, int harga, int stok, int stokMinimum) {
        if (kodeBarang == null || kodeBarang.isBlank()) {
            throw new IllegalArgumentException("Kode barang wajib diisi");
        }
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama produk wajib diisi");
        }
        if (harga <= 0) {
            throw new IllegalArgumentException("Harga harus lebih dari 0");
        }
        if (stok < 0 || stokMinimum < 0) {
            throw new IllegalArgumentException("Stok dan stok minimum tidak boleh negatif");
        }
        this.kodeBarang = kodeBarang;
        this.nama = nama;
        this.kategori = kategori == null ? "" : kategori;
        this.harga = harga;
        this.stok = stok;
        this.stokMinimum = stokMinimum;
    }

    public boolean isTersedia(int jumlah) {
        return jumlah > 0 && stok >= jumlah;
    }

    public void kurangiStok(int jumlah) throws StokTidakCukupException {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pengurangan stok harus > 0");
        }
        if (jumlah > stok) {
            throw new StokTidakCukupException(kodeBarang, jumlah, stok);
        }
        stok -= jumlah;
    }

    public void tambahStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah penambahan stok harus > 0");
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
            throw new IllegalArgumentException("Harga baru harus lebih dari 0");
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
        if (this == o) return true;
        if (!(o instanceof Produk produk)) return false;
        return kodeBarang.equals(produk.kodeBarang);
    }

    @Override
    public int hashCode() {
        return Objects.hash(kodeBarang);
    }
}

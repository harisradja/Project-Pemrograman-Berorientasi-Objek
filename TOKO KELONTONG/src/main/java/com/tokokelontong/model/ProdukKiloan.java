package com.tokokelontong.model;

/**
 * Produk curah/kiloan dengan harga tersimpan per kg dan stok/pembelian dalam gram.
 */
public class ProdukKiloan extends Produk {
    public ProdukKiloan(String kodeBarang, String nama, String kategori, int hargaPerKg, int stokGram, int stokMinimumGram) {
        super(kodeBarang, nama, kategori, hargaPerKg, stokGram, stokMinimumGram);
    }

    @Override
    public int hitungHarga(int gram) {
        if (gram <= 0) {
            throw new IllegalArgumentException("Berat pembelian (gram) harus > 0");
        }
        return (int) Math.round((getHarga() * (double) gram) / 1000.0);
    }

    @Override
    public String satuan() {
        return "gram";
    }
}

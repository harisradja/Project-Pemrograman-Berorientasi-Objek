package com.tokokelontong.model;

/**
 * Representasi satu baris item produk beserta kuantitas dan subtotal di dalam Transaksi.
 */
public class ItemTransaksi {
    private final Produk produk;
    private int jumlah;
    private int subtotal;

    ItemTransaksi(Produk produk, int jumlah) {
        if (produk == null) {
            throw new IllegalArgumentException("Produk wajib diisi");
        }
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah item harus > 0");
        }
        this.produk = produk;
        this.jumlah = jumlah;
        this.subtotal = produk.hitungHarga(jumlah);
    }

    void tambahJumlah(int tambahan) {
        if (tambahan <= 0) {
            throw new IllegalArgumentException("Tambahan jumlah harus > 0");
        }
        this.jumlah += tambahan;
        this.subtotal = produk.hitungHarga(this.jumlah);
    }

    public Produk getProduk() {
        return produk;
    }

    public int getJumlah() {
        return jumlah;
    }

    public int getSubtotal() {
        return subtotal;
    }
}

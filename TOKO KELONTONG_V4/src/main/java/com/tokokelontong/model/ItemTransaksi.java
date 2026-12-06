package com.tokokelontong.model;

import java.util.Objects;

public class ItemTransaksi {
    private final Produk produk;
    private int jumlah;
    private int subtotal;

    public ItemTransaksi(Produk produk, int jumlah) {
        this.produk = Objects.requireNonNull(produk, "Produk tidak boleh null.");
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah item harus lebih dari 0.");
        }
        this.jumlah = jumlah;
        this.subtotal = produk.hitungHarga(jumlah);
    }

    public void tambahJumlah(int tambahan) {
        if (tambahan <= 0) {
            throw new IllegalArgumentException("Tambahan jumlah harus lebih dari 0.");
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

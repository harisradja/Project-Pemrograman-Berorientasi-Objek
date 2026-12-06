package com.tokokelontong.model;

/**
 * Aktor PemilikToko yang mengelola produk, stok, peringatan, dan rekap omzet.
 */
public class PemilikToko extends Pengguna {
    public PemilikToko(String id, String nama, String username, String password) {
        super(id, nama, username, password);
    }

    @Override
    public String peran() {
        return "PemilikToko";
    }
}

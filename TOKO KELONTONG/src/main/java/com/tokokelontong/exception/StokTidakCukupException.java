package com.tokokelontong.exception;

/**
 * Dilempar saat jumlah stok yang diminta melebihi stok yang tersedia.
 */
public class StokTidakCukupException extends TokoException {
    private final String kodeBarang;
    private final int diminta;
    private final int tersedia;

    public StokTidakCukupException(String kodeBarang, int diminta, int tersedia) {
        super("Stok " + kodeBarang + " tidak cukup: diminta " + diminta + ", tersedia " + tersedia);
        this.kodeBarang = kodeBarang;
        this.diminta = diminta;
        this.tersedia = tersedia;
    }

    public String getKodeBarang() {
        return kodeBarang;
    }

    public int getDiminta() {
        return diminta;
    }

    public int getTersedia() {
        return tersedia;
    }
}

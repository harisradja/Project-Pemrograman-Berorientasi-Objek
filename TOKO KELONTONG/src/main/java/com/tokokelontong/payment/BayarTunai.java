package com.tokokelontong.payment;

import com.tokokelontong.exception.PembayaranGagalException;

/**
 * Implementasi pembayaran tunai beserta perhitungan kembalian.
 */
public class BayarTunai implements Pembayaran {
    private final int uangDiterima;

    public BayarTunai(int uangDiterima) {
        if (uangDiterima < 0) {
            throw new IllegalArgumentException("Uang diterima tidak boleh negatif");
        }
        this.uangDiterima = uangDiterima;
    }

    @Override
    public boolean bayar(int total) throws PembayaranGagalException {
        if (total <= 0) {
            throw new PembayaranGagalException(nama(), total, "total belanja harus lebih dari 0");
        }
        if (uangDiterima < total) {
            int kurang = total - uangDiterima;
            throw new PembayaranGagalException(nama(), total, "uang kurang Rp" + kurang);
        }
        return true;
    }

    public int hitungKembalian(int total) {
        return uangDiterima - total;
    }

    public int getUangDiterima() {
        return uangDiterima;
    }

    @Override
    public String nama() {
        return "Tunai";
    }

    @Override
    public String ringkasanNota(int total) {
        return String.format("Tunai         : Rp%,d%nKembalian     : Rp%,d",
                uangDiterima, hitungKembalian(total));
    }
}

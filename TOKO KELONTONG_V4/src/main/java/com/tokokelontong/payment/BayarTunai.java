package com.tokokelontong.payment;

import com.tokokelontong.exception.PembayaranGagalException;

public class BayarTunai implements Pembayaran {
    private final int uangDiterima;

    public BayarTunai(int uangDiterima) {
        if (uangDiterima < 0) {
            throw new IllegalArgumentException("Uang tunai tidak boleh negatif.");
        }
        this.uangDiterima = uangDiterima;
    }

    @Override
    public void bayar(int total) throws PembayaranGagalException {
        if (total <= 0) {
            throw new PembayaranGagalException("Tunai", total, uangDiterima, "total tagihan tidak valid");
        }
        if (uangDiterima < total) {
            int kurang = total - uangDiterima;
            throw new PembayaranGagalException(
                    "Tunai",
                    total,
                    uangDiterima,
                    "uang kurang Rp" + String.format("%,d", kurang)
            );
        }
    }

    public int hitungKembalian(int total) {
        return uangDiterima - total;
    }

    public int getUangDiterima() {
        return uangDiterima;
    }
}

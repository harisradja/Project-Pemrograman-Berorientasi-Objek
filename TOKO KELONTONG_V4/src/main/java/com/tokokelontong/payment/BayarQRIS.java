package com.tokokelontong.payment;

import com.tokokelontong.exception.PembayaranGagalException;

public class BayarQRIS implements Pembayaran {
    private final String kodeReferensi;
    private String status;

    public BayarQRIS(String kodeReferensi) {
        if (kodeReferensi == null || kodeReferensi.isBlank()) {
            throw new IllegalArgumentException("Kode referensi QRIS tidak boleh kosong.");
        }
        this.kodeReferensi = kodeReferensi;
        this.status = "MENUNGGU";
    }

    @Override
    public void bayar(int total) throws PembayaranGagalException {
        if (total <= 0) {
            this.status = "GAGAL";
            throw new PembayaranGagalException("QRIS", total, 0, "total tagihan harus lebih dari 0");
        }
        this.status = "BERHASIL";
    }

    public String getKodeReferensi() {
        return kodeReferensi;
    }

    public String getStatus() {
        return status;
    }
}

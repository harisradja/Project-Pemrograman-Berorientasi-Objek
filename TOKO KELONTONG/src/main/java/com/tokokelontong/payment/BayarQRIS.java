package com.tokokelontong.payment;

import com.tokokelontong.exception.PembayaranGagalException;

/**
 * Implementasi simulasi pembayaran non-tunai melalui QRIS.
 */
public class BayarQRIS implements Pembayaran {
    private final String kodeReferensi;
    private String status;

    public BayarQRIS(String kodeReferensi) {
        if (kodeReferensi == null || kodeReferensi.isBlank()) {
            throw new IllegalArgumentException("Kode referensi QRIS wajib diisi");
        }
        this.kodeReferensi = kodeReferensi;
        this.status = "MENUNGGU";
    }

    @Override
    public boolean bayar(int total) throws PembayaranGagalException {
        if (total <= 0) {
            this.status = "GAGAL";
            throw new PembayaranGagalException(nama(), total, "nominal transaksi tidak valid");
        }
        this.status = "BERHASIL";
        return true;
    }

    public String getKodeReferensi() {
        return kodeReferensi;
    }

    public String getStatus() {
        return status;
    }

    @Override
    public String nama() {
        return "QRIS";
    }

    @Override
    public String ringkasanNota(int total) {
        return "Metode        : QRIS (Ref: " + kodeReferensi + ")";
    }
}

package com.tokokelontong.exception;

/**
 * Dilempar ketika proses pembayaran gagal (misalnya uang tunai kurang atau tagihan tidak valid).
 */
public class PembayaranGagalException extends TokoKelontongException {
    private static final long serialVersionUID = 1L;
    private final String metode;
    private final int totalTagihan;
    private final int nominalDibayar;

    public PembayaranGagalException(String metode, int totalTagihan, int nominalDibayar, String alasan) {
        super("Pembayaran " + metode + " sebesar Rp" + String.format("%,d", totalTagihan) + " gagal: " + alasan);
        this.metode = metode;
        this.totalTagihan = totalTagihan;
        this.nominalDibayar = nominalDibayar;
    }

    public String getMetode() {
        return metode;
    }

    public int getTotalTagihan() {
        return totalTagihan;
    }

    public int getNominalDibayar() {
        return nominalDibayar;
    }
}

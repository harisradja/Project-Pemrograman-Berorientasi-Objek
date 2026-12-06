package com.tokokelontong.exception;

/**
 * Dilempar saat proses pembayaran gagal (misalnya uang tunai kurang atau nominal tidak valid).
 */
public class PembayaranGagalException extends TokoException {
    private final String metode;
    private final int total;
    private final String alasan;

    public PembayaranGagalException(String metode, int total, String alasan) {
        super("Pembayaran " + metode + " sebesar Rp" + total + " gagal: " + alasan);
        this.metode = metode;
        this.total = total;
        this.alasan = alasan;
    }

    public String getMetode() {
        return metode;
    }

    public int getTotal() {
        return total;
    }

    public String getAlasan() {
        return alasan;
    }
}

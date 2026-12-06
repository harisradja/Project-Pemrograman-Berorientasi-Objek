package com.tokokelontong.payment;

import com.tokokelontong.exception.PembayaranGagalException;

/**
 * Kontrak metode pembayaran yang dapat dipertukarkan secara polimorfik.
 */
public interface Pembayaran {
    boolean bayar(int total) throws PembayaranGagalException;

    String nama();

    default String ringkasanNota(int total) {
        return "Metode        : " + nama();
    }
}

package com.tokokelontong.exception;

/**
 * Exception induk (checked) untuk seluruh kesalahan bisnis yang dapat dipulihkan
 * pada Sistem Kasir dan Stok Toko Kelontong.
 */
public class TokoKelontongException extends Exception {
    private static final long serialVersionUID = 1L;

    public TokoKelontongException(String pesan) {
        super(pesan);
    }

    public TokoKelontongException(String pesan, Throwable sebab) {
        super(pesan, sebab);
    }
}

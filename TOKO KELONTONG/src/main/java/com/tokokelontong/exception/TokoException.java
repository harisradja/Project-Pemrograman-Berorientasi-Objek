package com.tokokelontong.exception;

/**
 * Induk exception bisnis untuk seluruh kesalahan yang dapat dipulihkan pada aplikasi Toko Kelontong.
 */
public class TokoException extends Exception {
    public TokoException(String pesan) {
        super(pesan);
    }

    public TokoException(String pesan, Throwable sebab) {
        super(pesan, sebab);
    }
}

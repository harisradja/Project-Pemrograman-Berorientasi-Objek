package com.tokokelontong.payment;

import com.tokokelontong.exception.PembayaranGagalException;

public interface Pembayaran {
    void bayar(int total) throws PembayaranGagalException;
}

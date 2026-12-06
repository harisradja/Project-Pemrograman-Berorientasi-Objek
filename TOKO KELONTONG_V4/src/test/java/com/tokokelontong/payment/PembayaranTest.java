package com.tokokelontong.payment;

import com.tokokelontong.exception.PembayaranGagalException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PembayaranTest {

    @Test
    @DisplayName("BayarTunai uang pas dan uang lebih berhasil dengan kembalian tepat")
    void bayarTunaiBerhasil() throws PembayaranGagalException {
        BayarTunai pas = new BayarTunai(15000);
        BayarTunai lebih = new BayarTunai(20000);
        pas.bayar(15000);
        lebih.bayar(15000);
        assertAll(
                () -> assertEquals(0, pas.hitungKembalian(15000)),
                () -> assertEquals(5000, lebih.hitungKembalian(15000))
        );
    }

    @Test
    @DisplayName("BayarTunai kurang 1 rupiah melempar PembayaranGagalException dengan detail kekurangan")
    void bayarTunaiKurangBatas() {
        BayarTunai kurang = new BayarTunai(14999);
        PembayaranGagalException ex = assertThrows(PembayaranGagalException.class, () -> kurang.bayar(15000));
        assertAll(
                () -> assertEquals("Tunai", ex.getMetode()),
                () -> assertEquals(15000, ex.getTotalTagihan()),
                () -> assertEquals(14999, ex.getNominalDibayar()),
                () -> assertTrue(ex.getMessage().contains("uang kurang"))
        );
    }

    @Test
    @DisplayName("BayarQRIS berhasil untuk total > 0 dan melempar PembayaranGagalException untuk total <= 0")
    void bayarQrisValidDanGagal() throws PembayaranGagalException {
        BayarQRIS qrisValid = new BayarQRIS("QR-10001");
        qrisValid.bayar(25000);
        assertEquals("BERHASIL", qrisValid.getStatus());

        BayarQRIS qrisGagal = new BayarQRIS("QR-10002");
        assertThrows(PembayaranGagalException.class, () -> qrisGagal.bayar(0));
        assertEquals("GAGAL", qrisGagal.getStatus());
    }
}

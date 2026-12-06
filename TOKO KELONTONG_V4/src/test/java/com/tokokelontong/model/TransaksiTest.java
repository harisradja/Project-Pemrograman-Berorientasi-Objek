package com.tokokelontong.model;

import com.tokokelontong.exception.PembayaranGagalException;
import com.tokokelontong.exception.StokTidakCukupException;
import com.tokokelontong.payment.BayarQRIS;
import com.tokokelontong.payment.BayarTunai;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TransaksiTest {
    private Kasir kasir;
    private ProdukKemasan minyak;
    private Transaksi trx;

    @BeforeEach
    void siapkan() {
        kasir = new Kasir("K01", "Budi", "kasir", "123");
        minyak = new ProdukKemasan("BRG02", "Minyak Goreng 1L", "Sembako", 18000, 8, 2, LocalDate.now().plusDays(30));
        trx = new Transaksi("TRX-001", kasir);
    }

    @Test
    @DisplayName("Penambahan produk sama digabung menjadi satu baris item dan akumulasi stok dicek")
    void gabungProdukSamaDanCekAkumulasiStok() throws StokTidakCukupException {
        trx.tambahItem(minyak, 5);
        trx.tambahItem(minyak, 3);

        assertAll(
                () -> assertEquals(1, trx.getItems().size()),
                () -> assertEquals(8, trx.getItems().get(0).getJumlah()),
                () -> assertEquals(144000, trx.hitungTotal())
        );

        StokTidakCukupException ex = assertThrows(StokTidakCukupException.class, () -> trx.tambahItem(minyak, 1));
        assertEquals(9, ex.getDiminta());
        assertEquals(8, ex.getTersedia());
    }

    @Test
    @DisplayName("Pembayaran gagal mengubah status ke DIBATALKAN dan stok produk tetap utuh")
    void bayarGagalStokTetapUtuh() throws StokTidakCukupException {
        trx.tambahItem(minyak, 3);
        assertThrows(PembayaranGagalException.class, () -> trx.bayar(new BayarTunai(50000)));
        assertAll(
                () -> assertEquals(StatusTransaksi.DIBATALKAN, trx.getStatus()),
                () -> assertEquals(8, minyak.getStok())
        );
    }

    @Test
    @DisplayName("Keranjang kosong dan transaksi yang sudah LUNAS menolak pembayaran")
    void tolakBayarKosongAtauSudahLunas() throws StokTidakCukupException, PembayaranGagalException {
        assertThrows(IllegalStateException.class, () -> trx.bayar(new BayarQRIS("QR-1")));

        trx.tambahItem(minyak, 2);
        trx.bayar(new BayarQRIS("QR-2"));
        assertEquals(StatusTransaksi.LUNAS, trx.getStatus());

        assertThrows(IllegalStateException.class, () -> trx.bayar(new BayarTunai(50000)));
    }
}

package com.tokokelontong.service;

import com.tokokelontong.exception.PembayaranGagalException;
import com.tokokelontong.exception.StokTidakCukupException;
import com.tokokelontong.model.Kasir;
import com.tokokelontong.model.Produk;
import com.tokokelontong.model.Transaksi;
import com.tokokelontong.payment.Pembayaran;
import com.tokokelontong.repository.Repository;
import java.util.Objects;

/**
 * Layanan pemrosesan transaksi penjualan dan checkout kasir.
 */
public class KasirService {
    private final Repository<Transaksi, String> transaksiRepo;
    private int nomorUrut = 1;

    public KasirService(Repository<Transaksi, String> transaksiRepo) {
        this.transaksiRepo = Objects.requireNonNull(transaksiRepo, "Repository transaksi wajib diisi.");
    }

    public Transaksi buatTransaksi(Kasir kasir) {
        String noTrx = String.format("TRX-%03d", nomorUrut++);
        return new Transaksi(noTrx, kasir);
    }

    public void tambahItem(Transaksi transaksi, Produk produk, int jumlah) throws StokTidakCukupException {
        Objects.requireNonNull(transaksi, "Transaksi tidak boleh null.");
        transaksi.tambahItem(produk, jumlah);
    }

    /**
     * Memproses pembayaran transaksi dan menyimpannya ke repository jika lunas.
     * Jika pembayaran gagal, transaksi dibatalkan dan tidak disimpan ke riwayat lunas.
     */
    public void prosesCheckout(Transaksi transaksi, Pembayaran metode)
            throws PembayaranGagalException, StokTidakCukupException {
        Objects.requireNonNull(transaksi, "Transaksi tidak boleh null.");
        transaksi.bayar(metode);
        transaksiRepo.simpan(transaksi);
    }
}

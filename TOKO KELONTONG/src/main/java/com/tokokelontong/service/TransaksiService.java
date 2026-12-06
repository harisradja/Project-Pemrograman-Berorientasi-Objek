package com.tokokelontong.service;

import com.tokokelontong.exception.PembayaranGagalException;
import com.tokokelontong.exception.StokTidakCukupException;
import com.tokokelontong.model.StatusTransaksi;
import com.tokokelontong.model.Transaksi;
import com.tokokelontong.payment.Pembayaran;
import com.tokokelontong.repository.Repository;
import java.time.LocalDate;
import java.util.List;

/**
 * Service yang mengatur alur checkout transaksi dan rekap penjualan harian.
 */
public class TransaksiService {
    private final Repository<Transaksi, String> transaksiRepo;
    private final Notifikasi notifikasi;

    public TransaksiService(Repository<Transaksi, String> transaksiRepo, Notifikasi notifikasi) {
        if (transaksiRepo == null || notifikasi == null) {
            throw new IllegalArgumentException("Repository dan Notifikasi wajib diisi");
        }
        this.transaksiRepo = transaksiRepo;
        this.notifikasi = notifikasi;
    }

    public void checkout(Transaksi transaksi, Pembayaran metode)
            throws PembayaranGagalException, StokTidakCukupException {
        if (transaksi == null || metode == null) {
            throw new IllegalArgumentException("Transaksi dan metode pembayaran wajib diisi");
        }
        if (transaksi.getItems().isEmpty()) {
            throw new IllegalStateException("Transaksi tidak memiliki item");
        }

        int total = transaksi.hitungTotal();
        try {
            metode.bayar(total);
        } catch (PembayaranGagalException e) {
            transaksi.batalkan();
            notifikasi.kirim("Transaksi " + transaksi.getNoTransaksi() + " dibatalkan: " + e.getMessage());
            throw e;
        }

        transaksi.tandaiLunas(metode);
        transaksiRepo.simpan(transaksi);
        notifikasi.kirim("Transaksi " + transaksi.getNoTransaksi()
                + " dibayar Rp" + total + " via " + metode.nama());
    }

    public List<Transaksi> rekapHarian(LocalDate tanggal) {
        return transaksiRepo.semua().stream()
                .filter(t -> t.getStatus() == StatusTransaksi.LUNAS)
                .filter(t -> t.getWaktu().toLocalDate().equals(tanggal))
                .toList();
    }

    public int totalOmzetHarian(LocalDate tanggal) {
        return rekapHarian(tanggal).stream()
                .mapToInt(Transaksi::hitungTotal)
                .sum();
    }
}

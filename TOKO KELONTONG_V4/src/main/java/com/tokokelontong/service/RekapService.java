package com.tokokelontong.service;

import com.tokokelontong.model.ItemTransaksi;
import com.tokokelontong.model.StatusTransaksi;
import com.tokokelontong.model.Transaksi;
import com.tokokelontong.repository.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Layanan rekap penjualan harian dan statistik unit terjual per produk.
 */
public class RekapService {
    private final Repository<Transaksi, String> transaksiRepo;

    public RekapService(Repository<Transaksi, String> transaksiRepo) {
        this.transaksiRepo = Objects.requireNonNull(transaksiRepo, "Repository transaksi wajib diisi.");
    }

    public List<Transaksi> transaksiLunasTanggal(LocalDate tanggal) {
        Objects.requireNonNull(tanggal, "Tanggal rekap wajib diisi.");
        return transaksiRepo.semua().stream()
                .filter(t -> t.getStatus() == StatusTransaksi.LUNAS)
                .filter(t -> t.getWaktu().toLocalDate().equals(tanggal))
                .toList();
    }

    public int hitungOmzetTanggal(LocalDate tanggal) {
        return transaksiLunasTanggal(tanggal).stream()
                .mapToInt(Transaksi::hitungTotal)
                .sum();
    }

    /**
     * Menghitung total kuantitas terjual per nama produk dalam urutan alfabetis ({@link TreeMap}).
     */
    public Map<String, Integer> unitTerjualPerProduk(LocalDate tanggal) {
        return transaksiLunasTanggal(tanggal).stream()
                .flatMap(t -> t.getItems().stream())
                .collect(Collectors.groupingBy(
                        item -> item.getProduk().getNama(),
                        TreeMap::new,
                        Collectors.summingInt(ItemTransaksi::getJumlah)
                ));
    }
}

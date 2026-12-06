package com.tokokelontong.service;

import com.tokokelontong.exception.DataTidakDitemukanException;
import com.tokokelontong.model.Produk;
import com.tokokelontong.repository.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Service untuk mengelola data produk, stok masuk, perubahan harga, dan peringatan stok/kedaluwarsa.
 */
public class InventarisService {
    private final Repository<Produk, String> produkRepo;

    public InventarisService(Repository<Produk, String> produkRepo) {
        if (produkRepo == null) {
            throw new IllegalArgumentException("Repository produk wajib diisi");
        }
        this.produkRepo = produkRepo;
    }

    public void tambahProduk(Produk produk) {
        produkRepo.simpan(produk);
    }

    public List<Produk> semuaProduk() {
        return produkRepo.semua();
    }

    public Optional<Produk> cariProduk(String kodeBarang) {
        if (kodeBarang == null) {
            return Optional.empty();
        }
        return produkRepo.cari(kodeBarang.toUpperCase());
    }

    public Produk ambilProduk(String kodeBarang) throws DataTidakDitemukanException {
        return produkRepo.ambil(kodeBarang.toUpperCase());
    }

    public void ubahHarga(String kodeBarang, int hargaBaru) throws DataTidakDitemukanException {
        Produk produk = ambilProduk(kodeBarang);
        produk.setHarga(hargaBaru);
    }

    public void tambahStok(String kodeBarang, int jumlah) throws DataTidakDitemukanException {
        Produk produk = ambilProduk(kodeBarang);
        produk.tambahStok(jumlah);
    }

    public boolean hapusProduk(String kodeBarang) {
        return produkRepo.hapus(kodeBarang.toUpperCase());
    }

    public List<Produk> daftarPeringatan(LocalDate hariIni) {
        return produkRepo.semua().stream()
                .filter(p -> p.perluPeringatan(hariIni))
                .toList();
    }
}

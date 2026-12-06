package com.tokokelontong.service;

import com.tokokelontong.exception.DataTidakDitemukanException;
import com.tokokelontong.model.Produk;
import com.tokokelontong.repository.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Layanan pengelolaan inventaris dan stok produk toko kelontong.
 */
public class InventarisService {
    private final Repository<Produk, String> produkRepo;

    public InventarisService(Repository<Produk, String> produkRepo) {
        this.produkRepo = Objects.requireNonNull(produkRepo, "Repository produk wajib diisi.");
    }

    public void tambahProduk(Produk produk) {
        Objects.requireNonNull(produk, "Produk tidak boleh null.");
        String kode = normalisasiKode(produk.getKodeBarang());
        if (produkRepo.ada(kode)) {
            throw new IllegalArgumentException("Produk dengan kode '" + kode + "' sudah terdaftar.");
        }
        produkRepo.simpan(produk);
    }

    public Produk ambilProduk(String kodeBarang) throws DataTidakDitemukanException {
        return produkRepo.ambil(normalisasiKode(kodeBarang));
    }

    public void ubahHarga(String kodeBarang, int hargaBaru) throws DataTidakDitemukanException {
        Produk produk = ambilProduk(kodeBarang);
        produk.setHarga(hargaBaru);
        produkRepo.simpan(produk);
    }

    public void tambahStokMasuk(String kodeBarang, int tambahan) throws DataTidakDitemukanException {
        Produk produk = ambilProduk(kodeBarang);
        produk.tambahStok(tambahan);
        produkRepo.simpan(produk);
    }

    public void hapusProduk(String kodeBarang) throws DataTidakDitemukanException {
        produkRepo.hapus(normalisasiKode(kodeBarang));
    }

    public List<Produk> semuaProduk() {
        return produkRepo.semua();
    }

    public List<Produk> daftarPeringatan(LocalDate hariIni) {
        Objects.requireNonNull(hariIni, "Tanggal acuan wajib diisi.");
        return produkRepo.semua().stream()
                .filter(p -> p.perluPeringatan(hariIni))
                .toList();
    }

    private String normalisasiKode(String kode) {
        if (kode == null || kode.isBlank()) {
            throw new IllegalArgumentException("Kode barang tidak boleh kosong.");
        }
        return kode.trim().toUpperCase(Locale.ROOT);
    }
}

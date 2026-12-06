package com.tokokelontong;

import com.tokokelontong.model.Kasir;
import com.tokokelontong.model.PemilikToko;
import com.tokokelontong.model.Pengguna;
import com.tokokelontong.model.Produk;
import com.tokokelontong.model.ProdukKemasan;
import com.tokokelontong.model.ProdukKiloan;
import com.tokokelontong.model.Transaksi;
import com.tokokelontong.repository.InMemoryRepository;
import com.tokokelontong.repository.Repository;
import com.tokokelontong.service.InventarisService;
import com.tokokelontong.service.Notifikasi;
import com.tokokelontong.service.NotifikasiKonsol;
import com.tokokelontong.service.TransaksiService;
import com.tokokelontong.ui.KonsolUI;
import java.time.LocalDate;

/**
 * Titik masuk aplikasi yang merakit seluruh dependensi (Composition Root).
 */
public class App {
    public static void main(String[] args) {
        Repository<Pengguna, String> penggunaRepo = new InMemoryRepository<>("Pengguna", Pengguna::getId);
        Repository<Produk, String> produkRepo = new InMemoryRepository<>("Produk", Produk::getKodeBarang);
        Repository<Transaksi, String> transaksiRepo = new InMemoryRepository<>("Transaksi", Transaksi::getNoTransaksi);
        Notifikasi notifikasi = new NotifikasiKonsol();

        isiDataAwal(penggunaRepo, produkRepo);

        InventarisService inventarisService = new InventarisService(produkRepo);
        TransaksiService transaksiService = new TransaksiService(transaksiRepo, notifikasi);
        KonsolUI ui = new KonsolUI(penggunaRepo, inventarisService, transaksiService);
        ui.jalankan();
    }

    private static void isiDataAwal(
            Repository<Pengguna, String> penggunaRepo,
            Repository<Produk, String> produkRepo) {
        penggunaRepo.simpan(new Kasir("K01", "Budi (Kasir)", "kasir", "123"));
        penggunaRepo.simpan(new PemilikToko("P01", "Siti (Pemilik)", "pemilik", "123"));

        LocalDate hariIni = LocalDate.now();
        produkRepo.simpan(new ProdukKemasan("BRG01", "Mi Instan", "Makanan", 3500, 50, 10, hariIni.plusMonths(6)));
        produkRepo.simpan(new ProdukKemasan("BRG02", "Minyak Goreng 1L", "Sembako", 18000, 8, 10, hariIni.plusDays(5)));
        produkRepo.simpan(new ProdukKemasan("BRG03", "Air Mineral 600ml", "Minuman", 4000, 30, 10, hariIni.plusMonths(12)));
        produkRepo.simpan(new ProdukKiloan("BRG04", "Beras Premium", "Sembako", 15000, 10000, 2000));
        produkRepo.simpan(new ProdukKiloan("BRG05", "Gula Pasir", "Sembako", 17000, 5000, 1000));
    }
}

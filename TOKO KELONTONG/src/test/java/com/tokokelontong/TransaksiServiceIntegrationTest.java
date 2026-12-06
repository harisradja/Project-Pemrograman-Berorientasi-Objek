package com.tokokelontong;

import static org.junit.jupiter.api.Assertions.*;

import com.tokokelontong.exception.DataTidakDitemukanException;
import com.tokokelontong.exception.PembayaranGagalException;
import com.tokokelontong.exception.StokTidakCukupException;
import com.tokokelontong.model.Kasir;
import com.tokokelontong.model.Produk;
import com.tokokelontong.model.ProdukKemasan;
import com.tokokelontong.model.ProdukKiloan;
import com.tokokelontong.model.StatusTransaksi;
import com.tokokelontong.model.Transaksi;
import com.tokokelontong.payment.BayarQRIS;
import com.tokokelontong.payment.BayarTunai;
import com.tokokelontong.repository.InMemoryRepository;
import com.tokokelontong.repository.Repository;
import com.tokokelontong.service.InventarisService;
import com.tokokelontong.service.TransaksiService;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class TransaksiServiceIntegrationTest {
    private Repository<Produk, String> produkRepo;
    private Repository<Transaksi, String> transaksiRepo;
    private List<String> logNotifikasi;
    private InventarisService inventarisService;
    private TransaksiService transaksiService;
    private Kasir kasir;
    private ProdukKemasan mieInstan;
    private ProdukKiloan beras;

    @BeforeEach
    void siapkan() {
        produkRepo = new InMemoryRepository<>("Produk", Produk::getKodeBarang);
        transaksiRepo = new InMemoryRepository<>("Transaksi", Transaksi::getNoTransaksi);
        logNotifikasi = new ArrayList<>();
        inventarisService = new InventarisService(produkRepo);
        transaksiService = new TransaksiService(transaksiRepo, logNotifikasi::add);

        kasir = new Kasir("K01", "Budi", "kasir", "123");
        mieInstan = new ProdukKemasan("BRG01", "Mi Instan", "Makanan", 3500, 10, 2, LocalDate.now().plusMonths(6));
        beras = new ProdukKiloan("BRG04", "Beras Premium", "Sembako", 15000, 5000, 1000);
        inventarisService.tambahProduk(mieInstan);
        inventarisService.tambahProduk(beras);
    }

    @Test
    @DisplayName("Integrasi: Checkout Tunai berhasil melunasi transaksi, mengurangi stok, dan menyimpan ke repo")
    void checkoutTunaiBerhasil() throws Exception {
        Transaksi trx = new Transaksi("TRX-001", kasir);
        trx.tambahItem(mieInstan, 2); // 7.000
        trx.tambahItem(beras, 2000); // 30.000 -> total 37.000

        transaksiService.checkout(trx, new BayarTunai(50000));

        assertAll(
                () -> assertEquals(StatusTransaksi.LUNAS, trx.getStatus()),
                () -> assertEquals(37000, trx.hitungTotal()),
                () -> assertEquals(8, mieInstan.getStok()),
                () -> assertEquals(3000, beras.getStok()),
                () -> assertEquals(1, transaksiRepo.semua().size()),
                () -> assertEquals(1, logNotifikasi.size()),
                () -> assertTrue(logNotifikasi.get(0).contains("TRX-001")));
    }

    @Test
    @DisplayName("Integrasi: Checkout QRIS berhasil melunasi transaksi dan mengubah status QRIS")
    void checkoutQrisBerhasil() throws Exception {
        Transaksi trx = new Transaksi("TRX-002", kasir);
        trx.tambahItem(mieInstan, 4); // 14.000
        BayarQRIS qris = new BayarQRIS("QR-999");

        transaksiService.checkout(trx, qris);

        assertAll(
                () -> assertEquals(StatusTransaksi.LUNAS, trx.getStatus()),
                () -> assertEquals("BERHASIL", qris.getStatus()),
                () -> assertEquals(6, mieInstan.getStok()),
                () -> assertTrue(trx.cetakNota().contains("QR-999")));
    }

    @Test
    @DisplayName("Integrasi: Checkout gagal (uang kurang) melempar exception, membatalkan transaksi, stok tetap utuh")
    void checkoutTunaiGagal() throws Exception {
        Transaksi trx = new Transaksi("TRX-003", kasir);
        trx.tambahItem(mieInstan, 3); // total 10.500

        PembayaranGagalException ex = assertThrows(
                PembayaranGagalException.class,
                () -> transaksiService.checkout(trx, new BayarTunai(5000)));

        assertAll(
                () -> assertTrue(ex.getMessage().contains("uang kurang Rp5500")),
                () -> assertEquals(StatusTransaksi.DIBATALKAN, trx.getStatus()),
                () -> assertEquals(10, mieInstan.getStok(), "Stok tidak boleh berkurang"),
                () -> assertTrue(transaksiRepo.semua().isEmpty(), "Transaksi gagal tidak disimpan"),
                () -> assertTrue(logNotifikasi.get(0).contains("dibatalkan")));
    }

    @Test
    @DisplayName("Produk yang sama ditambahkan dua kali digabung menjadi 1 baris item")
    void tambahProdukSamaDigabung() throws Exception {
        Transaksi trx = new Transaksi("TRX-004", kasir);
        trx.tambahItem(mieInstan, 2);
        trx.tambahItem(mieInstan, 3);

        assertAll(
                () -> assertEquals(1, trx.getItems().size()),
                () -> assertEquals(5, trx.getItems().get(0).getJumlah()),
                () -> assertEquals(17500, trx.hitungTotal()));
    }

    @Test
    @DisplayName("Penambahan item melebihi stok melempar StokTidakCukupException")
    void tambahItemMelebihiStok() {
        Transaksi trx = new Transaksi("TRX-005", kasir);
        assertThrows(StokTidakCukupException.class, () -> trx.tambahItem(mieInstan, 15));
    }

    @Test
    @DisplayName("Rekap harian menghitung omzet dari transaksi LUNAS pada hari ini")
    void rekapDanOmzetHarian() throws Exception {
        Transaksi t1 = new Transaksi("TRX-010", kasir);
        t1.tambahItem(mieInstan, 2); // 7.000
        transaksiService.checkout(t1, new BayarTunai(10000));

        Transaksi t2 = new Transaksi("TRX-011", kasir);
        t2.tambahItem(beras, 1000); // 15.000
        transaksiService.checkout(t2, new BayarQRIS("QR-100"));

        LocalDate hariIni = LocalDate.now();
        assertAll(
                () -> assertEquals(2, transaksiService.rekapHarian(hariIni).size()),
                () -> assertEquals(22000, transaksiService.totalOmzetHarian(hariIni)));
    }

    @Test
    @DisplayName("InventarisService melempar DataTidakDitemukanException untuk kode tidak ada")
    void inventarisAmbilProdukTidakAda() {
        assertThrows(DataTidakDitemukanException.class, () -> inventarisService.ambilProduk("BRG999"));
    }
}

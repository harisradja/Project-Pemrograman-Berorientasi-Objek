package com.tokokelontong.service;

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
import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TokoKelontongIntegrationTest {
    private Repository<Produk, String> produkRepo;
    private Repository<Transaksi, String> transaksiRepo;
    private InventarisService inventarisService;
    private KasirService kasirService;
    private RekapService rekapService;
    private Kasir kasir;
    private LocalDate hariIni;

    @BeforeEach
    void siapkan() {
        produkRepo = new InMemoryRepository<>("Produk", Produk::getKodeBarang);
        transaksiRepo = new InMemoryRepository<>("Transaksi", Transaksi::getNoTransaksi);
        inventarisService = new InventarisService(produkRepo);
        kasirService = new KasirService(transaksiRepo);
        rekapService = new RekapService(transaksiRepo);
        kasir = new Kasir("K01", "Budi", "kasir", "123");
        hariIni = LocalDate.now();

        inventarisService.tambahProduk(new ProdukKemasan("BRG01", "Mi Instan", "Makanan", 3500, 50, 10, hariIni.plusMonths(6)));
        inventarisService.tambahProduk(new ProdukKemasan("BRG02", "Minyak Goreng 1L", "Sembako", 18000, 8, 10, hariIni.plusDays(5)));
        inventarisService.tambahProduk(new ProdukKiloan("BRG04", "Beras Premium", "Sembako", 15000, 10000, 2000));
    }

    @Test
    @DisplayName("Integrasi 1: Checkout multi-produk tunai & QRIS memotong stok dan memperbarui RekapService")
    void integrasiCheckoutSuksesDanRekap() throws Exception {
        Transaksi trx1 = kasirService.buatTransaksi(kasir);
        kasirService.tambahItem(trx1, inventarisService.ambilProduk("BRG01"), 3);
        kasirService.tambahItem(trx1, inventarisService.ambilProduk("BRG04"), 2000);
        kasirService.prosesCheckout(trx1, new BayarTunai(50000));

        Transaksi trx2 = kasirService.buatTransaksi(kasir);
        kasirService.tambahItem(trx2, inventarisService.ambilProduk("BRG02"), 2);
        kasirService.prosesCheckout(trx2, new BayarQRIS("QR-8899"));

        assertAll(
                () -> assertEquals(47, inventarisService.ambilProduk("BRG01").getStok()),
                () -> assertEquals(6, inventarisService.ambilProduk("BRG02").getStok()),
                () -> assertEquals(8000, inventarisService.ambilProduk("BRG04").getStok()),
                () -> assertEquals(2, rekapService.transaksiLunasTanggal(hariIni).size()),
                () -> assertEquals(76500, rekapService.hitungOmzetTanggal(hariIni)),
                () -> assertTrue(trx1.cetakNota().contains("Kembalian"))
        );

        Map<String, Integer> unitTerjual = rekapService.unitTerjualPerProduk(hariIni);
        assertEquals("[Beras Premium, Mi Instan, Minyak Goreng 1L]", unitTerjual.keySet().toString());
        assertEquals(3, unitTerjual.get("Mi Instan"));
    }

    @Test
    @DisplayName("Integrasi 2: Checkout gagal tunai kurang membatalkan transaksi, menjaga stok, dan tidak masuk rekap")
    void integrasiCheckoutGagalRollback() throws DataTidakDitemukanException, StokTidakCukupException {
        Transaksi trx = kasirService.buatTransaksi(kasir);
        kasirService.tambahItem(trx, inventarisService.ambilProduk("BRG02"), 4);

        assertThrows(PembayaranGagalException.class, () -> kasirService.prosesCheckout(trx, new BayarTunai(50000)));
        assertAll(
                () -> assertEquals(StatusTransaksi.DIBATALKAN, trx.getStatus()),
                () -> assertEquals(8, inventarisService.ambilProduk("BRG02").getStok()),
                () -> assertTrue(transaksiRepo.semua().isEmpty()),
                () -> assertEquals(0, rekapService.hitungOmzetTanggal(hariIni))
        );
    }

    @Test
    @DisplayName("Integrasi 3: Pengelolaan inventaris, stok masuk, peringatan kedaluwarsa, dan tolak kode duplikat")
    void integrasiInventarisDanPeringatan() throws DataTidakDitemukanException {
        assertEquals(1, inventarisService.daftarPeringatan(hariIni).size());
        assertEquals("BRG02", inventarisService.daftarPeringatan(hariIni).get(0).getKodeBarang());

        inventarisService.tambahStokMasuk("BRG02", 5);
        assertEquals(13, inventarisService.ambilProduk("BRG02").getStok());

        Produk duplikat = new ProdukKiloan("brg04", "Beras Lain", "Sembako", 14000, 1000, 100);
        assertThrows(IllegalArgumentException.class, () -> inventarisService.tambahProduk(duplikat));
        assertThrows(DataTidakDitemukanException.class, () -> inventarisService.hapusProduk("BRG999"));
    }
}

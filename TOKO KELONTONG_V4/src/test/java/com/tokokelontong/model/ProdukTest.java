package com.tokokelontong.model;

import com.tokokelontong.exception.StokTidakCukupException;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class ProdukTest {
    private ProdukKemasan kemasan;
    private ProdukKiloan kiloan;
    private LocalDate acuan;

    @BeforeEach
    void siapkan() {
        acuan = LocalDate.of(2026, 12, 6);
        kemasan = new ProdukKemasan("BRG01", "Mi Instan", "Makanan", 3500, 10, 3, acuan.plusDays(10));
        kiloan = new ProdukKiloan("BRG04", "Beras Premium", "Sembako", 15000, 5000, 1000);
    }

    @ParameterizedTest(name = "kurangiStok valid: stok 10 dikurangi {0} -> sisa {1}")
    @CsvSource({"1, 9", "9, 1", "10, 0"})
    void kurangiStokValid(int jumlah, int sisaDiharapkan) throws StokTidakCukupException {
        kemasan.kurangiStok(jumlah);
        assertEquals(sisaDiharapkan, kemasan.getStok());
    }

    @ParameterizedTest(name = "kurangiStok tidak valid: jumlah {0} -> IllegalArgumentException")
    @CsvSource({"0", "-1", "-5"})
    void kurangiStokJumlahTidakValid(int jumlah) {
        assertThrows(IllegalArgumentException.class, () -> kemasan.kurangiStok(jumlah));
        assertEquals(10, kemasan.getStok());
    }

    @Test
    @DisplayName("kurangiStok melebihi stok (11 > 10) melempar StokTidakCukupException dan stok tetap")
    void kurangiStokMelebihiTersedia() {
        StokTidakCukupException ex = assertThrows(StokTidakCukupException.class, () -> kemasan.kurangiStok(11));
        assertAll(
                () -> assertEquals("BRG01", ex.getKodeBarang()),
                () -> assertEquals(11, ex.getDiminta()),
                () -> assertEquals(10, ex.getTersedia()),
                () -> assertEquals(10, kemasan.getStok())
        );
    }

    @Test
    @DisplayName("tambahStok dan setHarga menolak nilai <= 0 serta menerima nilai valid")
    void tambahStokDanUbahHarga() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> kemasan.tambahStok(0)),
                () -> assertThrows(IllegalArgumentException.class, () -> kemasan.setHarga(0))
        );
        kemasan.tambahStok(5);
        kemasan.setHarga(4000);
        assertAll(
                () -> assertEquals(15, kemasan.getStok()),
                () -> assertEquals(4000, kemasan.getHarga())
        );
    }

    @Test
    @DisplayName("ProdukKemasan.mendekatiKedaluwarsa batas tepat H+7 vs H+8")
    void batasKedaluwarsa() {
        ProdukKemasan tepat7Hari = new ProdukKemasan("BRG02", "Susu", "Minuman", 8000, 10, 2, acuan.plusDays(7));
        ProdukKemasan aman8Hari = new ProdukKemasan("BRG03", "Roti", "Makanan", 5000, 10, 2, acuan.plusDays(8));
        assertAll(
                () -> assertTrue(tepat7Hari.mendekatiKedaluwarsa(acuan)),
                () -> assertFalse(aman8Hari.mendekatiKedaluwarsa(acuan))
        );
    }

    @Test
    @DisplayName("ProdukKiloan menghitung harga proporsional gramasi dengan pembulatan")
    void hitungHargaKiloan() {
        assertAll(
                () -> assertEquals(30000, kiloan.hitungHarga(2000)),
                () -> assertEquals(3750, kiloan.hitungHarga(250)),
                () -> assertEquals("gram", kiloan.satuan())
        );
    }

    @Test
    @DisplayName("Dua objek Produk dengan kodeBarang sama (case-insensitive) dianggap satu di HashSet")
    void kesetaraanProdukDiHashSet() {
        Set<Produk> set = new HashSet<>();
        set.add(new ProdukKemasan("brg01", "Mi Instan", "Makanan", 3500, 10, 2, acuan.plusDays(20)));
        set.add(new ProdukKemasan("BRG01", "Mi Instan", "Makanan", 3500, 20, 2, acuan.plusDays(20)));
        assertEquals(1, set.size());
    }
}

package com.tokokelontong;

import static org.junit.jupiter.api.Assertions.*;

import com.tokokelontong.exception.StokTidakCukupException;
import com.tokokelontong.model.Produk;
import com.tokokelontong.model.ProdukKemasan;
import com.tokokelontong.model.ProdukKiloan;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ProdukTest {
    private ProdukKemasan mieInstan;
    private ProdukKiloan beras;
    private LocalDate hariIni;

    @BeforeEach
    void siapkan() {
        hariIni = LocalDate.of(2026, 12, 6);
        mieInstan = new ProdukKemasan("BRG01", "Mi Instan", "Makanan", 3500, 10, 5, hariIni.plusMonths(6));
        beras = new ProdukKiloan("BRG04", "Beras Premium", "Sembako", 15000, 10000, 2000);
    }

    @ParameterizedTest(name = "Stok 10 dikurangi {0} -> sisa {1}")
    @CsvSource({ "1, 9", "9, 1", "10, 0" })
    void kurangiStokValid(int jumlah, int sisaDiharapkan) throws Exception {
        mieInstan.kurangiStok(jumlah);
        assertEquals(sisaDiharapkan, mieInstan.getStok());
    }

    @ParameterizedTest(name = "Jumlah tidak valid ({0}) ditolak dengan IllegalArgumentException")
    @CsvSource({ "0", "-1", "-10" })
    void kurangiStokJumlahTidakValid(int jumlah) {
        assertThrows(IllegalArgumentException.class, () -> mieInstan.kurangiStok(jumlah));
        assertEquals(10, mieInstan.getStok(), "Stok tidak boleh berubah");
    }

    @Test
    @DisplayName("Stok 10 dikurangi 11 melempar StokTidakCukupException dan stok tetap 10")
    void kurangiStokMelebihiTersedia() {
        StokTidakCukupException ex = assertThrows(
                StokTidakCukupException.class,
                () -> mieInstan.kurangiStok(11));
        assertAll(
                () -> assertEquals("BRG01", ex.getKodeBarang()),
                () -> assertEquals(11, ex.getDiminta()),
                () -> assertEquals(10, ex.getTersedia()),
                () -> assertEquals(10, mieInstan.getStok()));
    }

    @Test
    @DisplayName("Perhitungan harga produk kemasan dan kiloan akurat")
    void hitungHargaKemasanDanKiloan() {
        assertAll(
                () -> assertEquals(10500, mieInstan.hitungHarga(3)),
                () -> assertEquals("pcs", mieInstan.satuan()),
                () -> assertEquals(30000, beras.hitungHarga(2000)),
                () -> assertEquals("gram", beras.satuan()));
    }

    @Test
    @DisplayName("Ubah harga ke 0 atau negatif ditolak")
    void setHargaTidakValid() {
        assertThrows(IllegalArgumentException.class, () -> mieInstan.setHarga(0));
        assertThrows(IllegalArgumentException.class, () -> mieInstan.setHarga(-500));
        assertEquals(3500, mieInstan.getHarga());
    }

    @Test
    @DisplayName("Peringatan aktif saat stok <= minimum atau kedaluwarsa <= 7 hari")
    void perluPeringatanStokDanKedaluwarsa() throws Exception {
        assertFalse(mieInstan.perluPeringatan(hariIni));
        mieInstan.kurangiStok(5); // sisa 5 == stokMinimum 5
        assertTrue(mieInstan.perluPeringatan(hariIni));

        ProdukKemasan minyakHampirExp = new ProdukKemasan(
                "BRG02", "Minyak Goreng", "Sembako", 18000, 20, 5, hariIni.plusDays(5));
        assertTrue(minyakHampirExp.perluPeringatan(hariIni));
    }

    @Test
    @DisplayName("Dua objek Produk berkode sama dianggap satu di HashSet (equals & hashCode)")
    void equalsDanHashCodeProduk() {
        Set<Produk> set = new HashSet<>();
        set.add(new ProdukKemasan("BRG01", "Mi Instan", "Makanan", 3500, 10, 5, hariIni.plusMonths(6)));
        set.add(new ProdukKemasan("BRG01", "Mi Instan", "Makanan", 3500, 20, 5, hariIni.plusMonths(6)));
        assertEquals(1, set.size());
    }
}

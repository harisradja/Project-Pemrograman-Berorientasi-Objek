package com.tokokelontong.repository;

import com.tokokelontong.exception.DataTidakDitemukanException;
import com.tokokelontong.model.Produk;
import com.tokokelontong.model.ProdukKiloan;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryRepositoryTest {
    private Repository<Produk, String> repo;
    private Produk beras;

    @BeforeEach
    void siapkan() {
        repo = new InMemoryRepository<>("Produk", Produk::getKodeBarang);
        beras = new ProdukKiloan("BRG04", "Beras Premium", "Sembako", 15000, 10000, 2000);
        repo.simpan(beras);
    }

    @Test
    @DisplayName("simpan, cari, dan ambil berhasil untuk entitas yang ada")
    void simpanCariAmbilBerhasil() throws DataTidakDitemukanException {
        assertTrue(repo.cari("BRG04").isPresent());
        assertEquals("Beras Premium", repo.ambil("BRG04").getNama());
        assertEquals(1, repo.semua().size());
    }

    @Test
    @DisplayName("cari mengembalikan Optional kosong dan ambil/hapus melempar DataTidakDitemukanException")
    void ambilAtauHapusTidakAda() {
        assertTrue(repo.cari("BRG99").isEmpty());
        DataTidakDitemukanException ex = assertThrows(DataTidakDitemukanException.class, () -> repo.ambil("BRG99"));
        assertEquals("Produk", ex.getJenisEntitas());
        assertEquals("BRG99", ex.getId());
        assertThrows(DataTidakDitemukanException.class, () -> repo.hapus("BRG99"));
    }
}

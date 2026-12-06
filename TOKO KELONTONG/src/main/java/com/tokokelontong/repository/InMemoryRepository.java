package com.tokokelontong.repository;

import com.tokokelontong.exception.DataTidakDitemukanException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * Implementasi Repository di memori menggunakan LinkedHashMap agar urutan masuk terjaga.
 */
public class InMemoryRepository<T, ID> implements Repository<T, ID> {
    private final String namaEntitas;
    private final Map<ID, T> data = new LinkedHashMap<>();
    private final Function<T, ID> extractorId;

    public InMemoryRepository(String namaEntitas, Function<T, ID> extractorId) {
        if (namaEntitas == null || namaEntitas.isBlank()) {
            throw new IllegalArgumentException("Nama entitas wajib diisi");
        }
        if (extractorId == null) {
            throw new IllegalArgumentException("Fungsi extractor ID tidak boleh null");
        }
        this.namaEntitas = namaEntitas;
        this.extractorId = extractorId;
    }

    @Override
    public void simpan(T entitas) {
        if (entitas == null) {
            throw new IllegalArgumentException("Entitas tidak boleh null");
        }
        data.put(extractorId.apply(entitas), entitas);
    }

    @Override
    public Optional<T> cari(ID id) {
        return Optional.ofNullable(data.get(id));
    }

    @Override
    public T ambil(ID id) throws DataTidakDitemukanException {
        T ditemukan = data.get(id);
        if (ditemukan == null) {
            throw new DataTidakDitemukanException(namaEntitas, String.valueOf(id));
        }
        return ditemukan;
    }

    @Override
    public List<T> semua() {
        return new ArrayList<>(data.values());
    }

    @Override
    public boolean hapus(ID id) {
        return data.remove(id) != null;
    }
}

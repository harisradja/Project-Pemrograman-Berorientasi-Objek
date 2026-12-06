package com.tokokelontong.repository;

import com.tokokelontong.exception.DataTidakDitemukanException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/**
 * Implementasi repository generik di memori menggunakan {@link LinkedHashMap}
 * untuk menjaga urutan masuk sekaligus menyediakan pencarian berbasis kunci yang cepat.
 */
public class InMemoryRepository<T, ID> implements Repository<T, ID> {
    private final String namaEntitas;
    private final Function<T, ID> ekstraktorKunci;
    private final Map<ID, T> data = new LinkedHashMap<>();

    public InMemoryRepository(String namaEntitas, Function<T, ID> ekstraktorKunci) {
        if (namaEntitas == null || namaEntitas.isBlank()) {
            throw new IllegalArgumentException("Nama entitas tidak boleh kosong.");
        }
        this.namaEntitas = namaEntitas;
        this.ekstraktorKunci = Objects.requireNonNull(ekstraktorKunci, "Ekstraktor kunci wajib diisi.");
    }

    @Override
    public void simpan(T entitas) {
        Objects.requireNonNull(entitas, "Entitas tidak boleh null.");
        ID id = Objects.requireNonNull(ekstraktorKunci.apply(entitas), "Kunci entitas tidak boleh null.");
        data.put(id, entitas);
    }

    @Override
    public Optional<T> cari(ID id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(data.get(id));
    }

    @Override
    public T ambil(ID id) throws DataTidakDitemukanException {
        return cari(id).orElseThrow(() -> new DataTidakDitemukanException(namaEntitas, String.valueOf(id)));
    }

    @Override
    public void hapus(ID id) throws DataTidakDitemukanException {
        if (id == null || !data.containsKey(id)) {
            throw new DataTidakDitemukanException(namaEntitas, String.valueOf(id));
        }
        data.remove(id);
    }

    @Override
    public boolean ada(ID id) {
        return id != null && data.containsKey(id);
    }

    @Override
    public List<T> semua() {
        return List.copyOf(data.values());
    }
}

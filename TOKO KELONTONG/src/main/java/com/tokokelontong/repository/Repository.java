package com.tokokelontong.repository;

import com.tokokelontong.exception.DataTidakDitemukanException;
import java.util.List;
import java.util.Optional;

/**
 * Kontrak repository generik untuk menyimpan dan mengambil entitas berdasarkan ID.
 */
public interface Repository<T, ID> {
    void simpan(T entitas);

    Optional<T> cari(ID id);

    T ambil(ID id) throws DataTidakDitemukanException;

    List<T> semua();

    boolean hapus(ID id);
}

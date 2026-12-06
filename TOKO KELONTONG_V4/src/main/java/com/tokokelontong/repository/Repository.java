package com.tokokelontong.repository;

import com.tokokelontong.exception.DataTidakDitemukanException;
import java.util.List;
import java.util.Optional;

/**
 * Kontrak repository generik untuk operasi CRUD entitas di memori.
 *
 * @param <T>  tipe entitas
 * @param <ID> tipe pengenal unik entitas
 */
public interface Repository<T, ID> {
    void simpan(T entitas);

    Optional<T> cari(ID id);

    T ambil(ID id) throws DataTidakDitemukanException;

    void hapus(ID id) throws DataTidakDitemukanException;

    boolean ada(ID id);

    List<T> semua();
}

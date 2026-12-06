package com.tokokelontong.exception;

/**
 * Dilempar ketika entitas yang dicari dengan ID tertentu tidak ditemukan di repository.
 */
public class DataTidakDitemukanException extends TokoKelontongException {
    private static final long serialVersionUID = 1L;
    private final String jenisEntitas;
    private final String id;

    public DataTidakDitemukanException(String jenisEntitas, String id) {
        super(jenisEntitas + " dengan id '" + id + "' tidak ditemukan");
        this.jenisEntitas = jenisEntitas;
        this.id = id;
    }

    public String getJenisEntitas() {
        return jenisEntitas;
    }

    public String getId() {
        return id;
    }
}

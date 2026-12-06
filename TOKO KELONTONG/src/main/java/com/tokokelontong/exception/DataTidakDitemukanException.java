package com.tokokelontong.exception;

/**
 * Dilempar saat entitas dengan ID tertentu tidak ditemukan di repository.
 */
public class DataTidakDitemukanException extends TokoException {
    private final String jenisData;
    private final String id;

    public DataTidakDitemukanException(String jenisData, String id) {
        super(jenisData + " dengan id '" + id + "' tidak ditemukan");
        this.jenisData = jenisData;
        this.id = id;
    }

    public String getJenisData() {
        return jenisData;
    }

    public String getId() {
        return id;
    }
}

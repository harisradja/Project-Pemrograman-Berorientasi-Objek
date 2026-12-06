package com.tokokelontong.model;

/**
 * Kelas abstrak induk bagi seluruh aktor pengguna sistem (Kasir, PemilikToko).
 */
public abstract class Pengguna {
    private final String id;
    private final String nama;
    private final String username;
    private final String password;

    protected Pengguna(String id, String nama, String username, String password) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID pengguna wajib diisi");
        }
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama pengguna wajib diisi");
        }
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username wajib diisi");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password wajib diisi");
        }
        this.id = id;
        this.nama = nama;
        this.username = username;
        this.password = password;
    }

    public boolean login(String username, String password) {
        return this.username.equals(username) && this.password.equals(password);
    }

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public String getUsername() {
        return username;
    }

    public abstract String peran();
}

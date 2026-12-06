package com.tokokelontong.model;

/**
 * Kelas abstrak induk untuk pengguna sistem (Kasir dan PemilikToko).
 */
public abstract class Pengguna {
    private final String id;
    private final String nama;
    private final String username;
    private final String password;

    public Pengguna(String id, String nama, String username, String password) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID pengguna tidak boleh kosong.");
        }
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama pengguna tidak boleh kosong.");
        }
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username tidak boleh kosong.");
        }
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password tidak boleh kosong.");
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

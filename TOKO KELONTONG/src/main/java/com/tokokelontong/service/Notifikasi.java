package com.tokokelontong.service;

/**
 * Kontrak pengiriman notifikasi agar service tidak bergantung pada implementasi konsol/WA tertentu.
 */
public interface Notifikasi {
    void kirim(String pesan);
}

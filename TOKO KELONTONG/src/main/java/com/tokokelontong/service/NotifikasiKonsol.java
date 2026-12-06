package com.tokokelontong.service;

/**
 * Implementasi notifikasi sederhana ke konsol.
 */
public class NotifikasiKonsol implements Notifikasi {
    @Override
    public void kirim(String pesan) {
        System.out.println("[notif] " + pesan);
    }
}

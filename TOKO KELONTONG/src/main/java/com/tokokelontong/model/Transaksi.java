package com.tokokelontong.model;

import com.tokokelontong.exception.StokTidakCukupException;
import com.tokokelontong.payment.Pembayaran;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Entitas pusat transaksi penjualan yang berkomposisi dengan ItemTransaksi.
 */
public class Transaksi {
    private final String noTransaksi;
    private final LocalDateTime waktu;
    private StatusTransaksi status;
    private final Kasir kasir;
    private final Map<Produk, ItemTransaksi> items;
    private Pembayaran metodePembayaran;

    public Transaksi(String noTransaksi, Kasir kasir) {
        if (noTransaksi == null || noTransaksi.isBlank()) {
            throw new IllegalArgumentException("Nomor transaksi wajib diisi");
        }
        if (kasir == null) {
            throw new IllegalArgumentException("Kasir wajib diisi");
        }
        this.noTransaksi = noTransaksi;
        this.waktu = LocalDateTime.now();
        this.status = StatusTransaksi.BARU;
        this.kasir = kasir;
        this.items = new LinkedHashMap<>();
    }

    public void tambahItem(Produk produk, int jumlah) throws StokTidakCukupException {
        if (status != StatusTransaksi.BARU) {
            throw new IllegalStateException("Transaksi sudah dikunci dan tidak dapat diubah");
        }
        if (produk == null) {
            throw new IllegalArgumentException("Produk tidak boleh null");
        }
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pembelian harus > 0");
        }

        ItemTransaksi sudahAda = items.get(produk);
        int totalDiminta = (sudahAda == null ? 0 : sudahAda.getJumlah()) + jumlah;
        if (!produk.isTersedia(totalDiminta)) {
            throw new StokTidakCukupException(produk.getKodeBarang(), totalDiminta, produk.getStok());
        }

        if (sudahAda == null) {
            items.put(produk, new ItemTransaksi(produk, jumlah));
        } else {
            sudahAda.tambahJumlah(jumlah);
        }
    }

    public int hitungTotal() {
        int total = 0;
        for (ItemTransaksi item : items.values()) {
            total += item.getSubtotal();
        }
        return total;
    }

    public void tandaiLunas(Pembayaran metode) throws StokTidakCukupException {
        if (status != StatusTransaksi.BARU) {
            throw new IllegalStateException("Hanya transaksi BARU yang dapat dilunasi");
        }
        if (items.isEmpty()) {
            throw new IllegalStateException("Tidak dapat melunasi transaksi kosong");
        }
        for (ItemTransaksi item : items.values()) {
            item.getProduk().kurangiStok(item.getJumlah());
        }
        this.metodePembayaran = metode;
        this.status = StatusTransaksi.LUNAS;
    }

    public void batalkan() {
        if (status == StatusTransaksi.BARU) {
            this.status = StatusTransaksi.DIBATALKAN;
        }
    }

    public String cetakNota() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        StringBuilder sb = new StringBuilder();
        sb.append("\n========== NOTA BELANJA ==========\n");
        sb.append("No. Transaksi : ").append(noTransaksi).append("\n");
        sb.append("Waktu         : ").append(waktu.format(fmt)).append("\n");
        sb.append("Kasir         : ").append(kasir.getNama()).append("\n");
        sb.append("----------------------------------\n");
        for (ItemTransaksi item : items.values()) {
            sb.append(String.format("%-16s %4d %-4s Rp%,d\n",
                    item.getProduk().getNama(),
                    item.getJumlah(),
                    item.getProduk().satuan(),
                    item.getSubtotal()));
        }
        sb.append("----------------------------------\n");
        int total = hitungTotal();
        sb.append(String.format("TOTAL         : Rp%,d\n", total));
        if (metodePembayaran != null) {
            sb.append(metodePembayaran.ringkasanNota(total)).append("\n");
        }
        sb.append("Status        : ").append(status).append("\n");
        sb.append("==================================\n");
        return sb.toString();
    }

    public String getNoTransaksi() {
        return noTransaksi;
    }

    public LocalDateTime getWaktu() {
        return waktu;
    }

    public StatusTransaksi getStatus() {
        return status;
    }

    public Kasir getKasir() {
        return kasir;
    }

    public List<ItemTransaksi> getItems() {
        return Collections.unmodifiableList(new ArrayList<>(items.values()));
    }
}

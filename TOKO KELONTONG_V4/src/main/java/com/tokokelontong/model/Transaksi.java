package com.tokokelontong.model;

import com.tokokelontong.exception.PembayaranGagalException;
import com.tokokelontong.exception.StokTidakCukupException;
import com.tokokelontong.payment.BayarQRIS;
import com.tokokelontong.payment.BayarTunai;
import com.tokokelontong.payment.Pembayaran;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Pusat proses transaksi penjualan. Menggunakan {@link LinkedHashMap} agar penambahan
 * produk yang sama digabung dan validasi stok memperhitungkan akumulasi kuantitas.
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
            throw new IllegalArgumentException("Nomor transaksi tidak boleh kosong.");
        }
        this.noTransaksi = noTransaksi;
        this.waktu = LocalDateTime.now();
        this.status = StatusTransaksi.BARU;
        this.kasir = Objects.requireNonNull(kasir, "Kasir tidak boleh null.");
        this.items = new LinkedHashMap<>();
    }

    /**
     * Menambahkan item produk ke transaksi. Jika produk sudah ada di keranjang,
     * jumlahnya digabungkan dan divalidasi secara kumulatif terhadap stok tersedia.
     */
    public void tambahItem(Produk produk, int jumlah) throws StokTidakCukupException {
        pastikanStatus(StatusTransaksi.BARU);
        Objects.requireNonNull(produk, "Produk tidak boleh null.");
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah item harus lebih dari 0.");
        }

        ItemTransaksi existing = items.get(produk);
        int totalDiminta = (existing == null ? 0 : existing.getJumlah()) + jumlah;
        if (!produk.isTersedia(totalDiminta)) {
            throw new StokTidakCukupException(produk.getKodeBarang(), totalDiminta, produk.getStok());
        }

        if (existing == null) {
            items.put(produk, new ItemTransaksi(produk, jumlah));
        } else {
            existing.tambahJumlah(jumlah);
        }
    }

    public int hitungTotal() {
        int total = 0;
        for (ItemTransaksi item : items.values()) {
            total += item.getSubtotal();
        }
        return total;
    }

    /**
     * Memproses pembayaran transaksi. Jika pembayaran gagal, status transaksi
     * diubah menjadi {@link StatusTransaksi#DIBATALKAN}, stok tetap utuh, dan
     * exception dilempar ulang ke pemanggil.
     */
    public void bayar(Pembayaran metode) throws PembayaranGagalException, StokTidakCukupException {
        pastikanStatus(StatusTransaksi.BARU);
        Objects.requireNonNull(metode, "Metode pembayaran tidak boleh null.");
        if (items.isEmpty()) {
            throw new IllegalStateException("Transaksi tidak memiliki item untuk dibayar.");
        }

        for (ItemTransaksi item : items.values()) {
            Produk p = item.getProduk();
            if (!p.isTersedia(item.getJumlah())) {
                throw new StokTidakCukupException(p.getKodeBarang(), item.getJumlah(), p.getStok());
            }
        }

        int total = hitungTotal();
        try {
            metode.bayar(total);
        } catch (PembayaranGagalException e) {
            this.status = StatusTransaksi.DIBATALKAN;
            throw e;
        }

        for (ItemTransaksi item : items.values()) {
            item.getProduk().kurangiStok(item.getJumlah());
        }
        this.metodePembayaran = metode;
        this.status = StatusTransaksi.LUNAS;
    }

    public void batalkan() {
        pastikanStatus(StatusTransaksi.BARU);
        this.status = StatusTransaksi.DIBATALKAN;
    }

    private void pastikanStatus(StatusTransaksi diharapkan) {
        if (this.status != diharapkan) {
            throw new IllegalStateException(
                    "Operasi tidak diizinkan: status transaksi " + this.status + ", seharusnya " + diharapkan
            );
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
        if (metodePembayaran instanceof BayarTunai tunai) {
            sb.append(String.format("Tunai         : Rp%,d\n", tunai.getUangDiterima()));
            sb.append(String.format("Kembalian     : Rp%,d\n", tunai.hitungKembalian(total)));
        } else if (metodePembayaran instanceof BayarQRIS qris) {
            sb.append("Metode        : QRIS (Ref: ").append(qris.getKodeReferensi()).append(")\n");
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

    public List<ItemTransaksi> getItems() {
        return List.copyOf(items.values());
    }
}

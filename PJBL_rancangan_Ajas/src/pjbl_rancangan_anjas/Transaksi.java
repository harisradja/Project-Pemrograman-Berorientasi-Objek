/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pjbl_rancangan_anjas;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Merepresentasikan satu transaksi penjualan.
 * Memiliki relasi KOMPOSISI dengan ItemTransaksi dan memakai STRATEGY PATTERN
 * melalui interface Pembayaran untuk memproses pelunasan.
 * @author AnjasAnjasAnjas
 */
public class Transaksi {

    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    private final String idTransaksi;
    private final LocalDateTime tanggal;
    private final List<ItemTransaksi> daftarItem;
    private double totalBelanja;
    private Pembayaran metodePembayaran;
    private boolean selesai;

    public Transaksi(String idTransaksi) {
        if (idTransaksi == null || idTransaksi.isBlank()) {
            throw new IllegalArgumentException("ID transaksi tidak boleh kosong");
        }
        this.idTransaksi = idTransaksi;
        this.tanggal = LocalDateTime.now();
        this.daftarItem = new ArrayList<>();
        this.totalBelanja = 0;
        this.selesai = false;
    }

    /** Menambahkan item belanja ke transaksi setelah validasi aturan produk dan stok. */
    public void tambahItem(Produk produk, double jumlah) {
        pastikanBelumSelesai();
        if (produk == null) {
            throw new IllegalArgumentException("Produk tidak boleh null");
        }

        // ItemTransaksi memvalidasi jumlah > 0, bilangan bulat (kemasan), dan status kadaluarsa
        ItemTransaksi itemBaru = new ItemTransaksi(produk, jumlah);
        double akumulasiJumlah = totalJumlahProduk(produk) + jumlah;
        if (akumulasiJumlah > produk.getStok()) {
            throw new IllegalStateException("Stok " + produk.getNama() + " tidak cukup");
        }

        daftarItem.add(itemBaru);
        hitungTotal();
    }

    /** Menghitung ulang total belanja dari seluruh item di keranjang. */
    public double hitungTotal() {
        double total = 0;
        for (ItemTransaksi item : daftarItem) {
            total += item.getSubtotal();
        }
        this.totalBelanja = total;
        return totalBelanja;
    }

    /**
     * Memproses pembayaran memakai strategi Pembayaran yang dipilih.
     * Stok produk hanya dikurangi jika pembayaran berhasil.
     */
    public boolean prosesPembayaran(Pembayaran metode) {
        pastikanBelumSelesai();
        if (daftarItem.isEmpty()) {
            throw new IllegalStateException("Keranjang belanja masih kosong");
        }
        if (metode == null) {
            throw new IllegalArgumentException("Metode pembayaran tidak boleh null");
        }

        for (ItemTransaksi item : daftarItem) {
            Produk produk = item.getProduk();
            if (totalJumlahProduk(produk) > produk.getStok()) {
                throw new IllegalStateException("Stok " + produk.getNama() + " tidak cukup");
            }
        }

        double total = hitungTotal();
        if (!metode.proses(total)) {
            return false;
        }

        for (ItemTransaksi item : daftarItem) {
            item.getProduk().kurangiStok(item.getJumlah());
        }
        this.metodePembayaran = metode;
        this.selesai = true;
        return true;
    }

    /** Menyusun teks struk belanja untuk ditampilkan ke layar. */
    public String cetakStruk() {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("             STRUK BELANJA              \n");
        sb.append("========================================\n");
        sb.append(String.format("ID Transaksi : %s%n", idTransaksi));
        sb.append(String.format("Tanggal      : %s%n", tanggal.format(FORMAT_TANGGAL)));
        sb.append("----------------------------------------\n");
        for (ItemTransaksi item : daftarItem) {
            sb.append(String.format("%-18s x %-5.2f @ Rp%,8.0f = Rp%,9.0f%n",
                    item.getProduk().getNama(),
                    item.getJumlah(),
                    item.getHargaSatuan(),
                    item.getSubtotal()));
        }
        sb.append("----------------------------------------\n");
        sb.append(String.format("Total Belanja: Rp%,.0f%n", totalBelanja));
        if (metodePembayaran instanceof BayarTunai tunai) {
            sb.append("Metode       : Tunai\n");
            sb.append(String.format("Uang Bayar   : Rp%,.0f%n", tunai.getUangBayar()));
            sb.append(String.format("Kembalian    : Rp%,.0f%n", tunai.hitungKembalian()));
        } else if (metodePembayaran instanceof BayarQris qris) {
            sb.append("Metode       : QRIS\n");
            sb.append(String.format("Referensi    : %s%n", qris.getReferensi()));
        }
        sb.append(String.format("Status       : %s%n", selesai ? "LUNAS" : "BELUM DIBAYAR"));
        sb.append("========================================");
        return sb.toString();
    }

    private void pastikanBelumSelesai() {
        if (selesai) {
            throw new IllegalStateException("Transaksi sudah selesai dan tidak bisa diubah");
        }
    }

    private double totalJumlahProduk(Produk produk) {
        double totalJumlah = 0;
        for (ItemTransaksi item : daftarItem) {
            if (item.getProduk().getIdProduk().equalsIgnoreCase(produk.getIdProduk())) {
                totalJumlah += item.getJumlah();
            }
        }
        return totalJumlah;
    }

    public String getIdTransaksi() {
        return idTransaksi;
    }

    public LocalDateTime getTanggal() {
        return tanggal;
    }

    public List<ItemTransaksi> getDaftarItem() {
        return Collections.unmodifiableList(daftarItem);
    }

    public double getTotalBelanja() {
        return totalBelanja;
    }

    public Pembayaran getMetodePembayaran() {
        return metodePembayaran;
    }

    public boolean isSelesai() {
        return selesai;
    }
}

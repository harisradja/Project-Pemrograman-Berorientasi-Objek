/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pjbl_rancangan_anjas;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Mencatat rekapitulasi penjualan harian (jumlah transaksi dan total omzet).
 * @author AnjasAnjasAnjas
 */
public class LaporanHarian {

    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter FORMAT_JAM =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    private final LocalDate tanggal;
    private double totalOmzet;
    private int jumlahTransaksi;
    private final List<Transaksi> daftarTransaksi;

    public LaporanHarian() {
        this(LocalDate.now());
    }

    public LaporanHarian(LocalDate tanggal) {
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal laporan tidak boleh null");
        }
        this.tanggal = tanggal;
        this.totalOmzet = 0;
        this.jumlahTransaksi = 0;
        this.daftarTransaksi = new ArrayList<>();
    }

    /** Menambahkan transaksi yang sudah lunas ke laporan harian. */
    public void catatTransaksi(Transaksi transaksi) {
        if (transaksi == null) {
            throw new IllegalArgumentException("Transaksi tidak boleh null");
        }
        if (!transaksi.isSelesai()) {
            throw new IllegalStateException("Hanya transaksi lunas yang dapat dicatat ke laporan");
        }
        for (Transaksi t : daftarTransaksi) {
            if (t == transaksi || t.getIdTransaksi().equalsIgnoreCase(transaksi.getIdTransaksi())) {
                throw new IllegalStateException("Transaksi sudah tercatat: " + transaksi.getIdTransaksi());
            }
        }

        daftarTransaksi.add(transaksi);
        totalOmzet += transaksi.getTotalBelanja();
        jumlahTransaksi++;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public double getTotalOmzet() {
        return totalOmzet;
    }

    public int getJumlahTransaksi() {
        return jumlahTransaksi;
    }

    public List<Transaksi> getDaftarTransaksi() {
        return Collections.unmodifiableList(daftarTransaksi);
    }

    /** Format teks laporan harian untuk PemilikToko.lihatLaporan(). */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("            LAPORAN HARIAN              \n");
        sb.append("========================================\n");
        sb.append(String.format("Tanggal          : %s%n", tanggal.format(FORMAT_TANGGAL)));
        sb.append(String.format("Jumlah Transaksi : %d%n", jumlahTransaksi));
        sb.append(String.format("Total Omzet      : Rp%,.0f%n", totalOmzet));
        sb.append("----------------------------------------\n");
        if (daftarTransaksi.isEmpty()) {
            sb.append("Belum ada transaksi yang tercatat.\n");
        } else {
            sb.append("Rincian Transaksi:\n");
            for (Transaksi t : daftarTransaksi) {
                sb.append(String.format("- %s (%s) : Rp%,.0f%n",
                        t.getIdTransaksi(),
                        t.getTanggal().format(FORMAT_JAM),
                        t.getTotalBelanja()));
            }
        }
        sb.append("========================================");
        return sb.toString();
    }
}

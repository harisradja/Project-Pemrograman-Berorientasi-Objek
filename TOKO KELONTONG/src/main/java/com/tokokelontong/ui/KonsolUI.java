package com.tokokelontong.ui;

import com.tokokelontong.exception.DataTidakDitemukanException;
import com.tokokelontong.exception.PembayaranGagalException;
import com.tokokelontong.exception.StokTidakCukupException;
import com.tokokelontong.model.Kasir;
import com.tokokelontong.model.PemilikToko;
import com.tokokelontong.model.Pengguna;
import com.tokokelontong.model.Produk;
import com.tokokelontong.model.ProdukKemasan;
import com.tokokelontong.model.ProdukKiloan;
import com.tokokelontong.model.Transaksi;
import com.tokokelontong.payment.BayarQRIS;
import com.tokokelontong.payment.BayarTunai;
import com.tokokelontong.payment.Pembayaran;
import com.tokokelontong.repository.Repository;
import com.tokokelontong.service.InventarisService;
import com.tokokelontong.service.TransaksiService;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/**
 * Antarmuka konsol untuk interaksi Kasir dan PemilikToko.
 */
public class KonsolUI {
    private final Scanner scanner = new Scanner(System.in);
    private final Repository<Pengguna, String> penggunaRepo;
    private final InventarisService inventarisService;
    private final TransaksiService transaksiService;
    private int nomorUrutTransaksi = 1;

    public KonsolUI(
            Repository<Pengguna, String> penggunaRepo,
            InventarisService inventarisService,
            TransaksiService transaksiService) {
        this.penggunaRepo = penggunaRepo;
        this.inventarisService = inventarisService;
        this.transaksiService = transaksiService;
    }

    public void jalankan() {
        while (true) {
            System.out.println("\n=== SISTEM KASIR & STOK TOKO KELONTONG ===");
            System.out.println("1. Login");
            System.out.println("0. Keluar");
            int pilih = bacaInt("Pilih menu: ");

            if (pilih == 0) {
                System.out.println("Terima kasih!");
                break;
            } else if (pilih == 1) {
                Pengguna user = prosesLogin();
                if (user instanceof Kasir kasir) {
                    menuKasir(kasir);
                } else if (user instanceof PemilikToko pemilik) {
                    menuPemilik(pemilik);
                }
            } else {
                System.out.println("Pilihan tidak valid.");
            }
        }
    }

    private Pengguna prosesLogin() {
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();

        for (Pengguna p : penggunaRepo.semua()) {
            if (p.login(username, password)) {
                System.out.println("Login berhasil! Selamat datang, " + p.getNama() + " [" + p.peran() + "]");
                return p;
            }
        }
        System.out.println("Username atau password salah.");
        return null;
    }

    private void menuKasir(Kasir kasir) {
        while (true) {
            System.out.println("\n--- MENU KASIR ---");
            System.out.println("1. Lihat Daftar Produk");
            System.out.println("2. Buat Transaksi Penjualan");
            System.out.println("0. Logout");
            int pilih = bacaInt("Pilih menu: ");

            switch (pilih) {
                case 1 -> tampilkanDaftarProduk();
                case 2 -> buatTransaksi(kasir);
                case 0 -> {
                    System.out.println("Logout berhasil.");
                    return;
                }
                default -> System.out.println("Pilihan tidak valid.");
            }
        }
    }

    private void menuPemilik(PemilikToko pemilik) {
        while (true) {
            System.out.println("\n--- MENU PEMILIK TOKO (" + pemilik.getNama() + ") ---");
            System.out.println("1. Lihat Daftar Produk");
            System.out.println("2. Edit Produk");
            System.out.println("3. Lihat Peringatan Stok & Kedaluwarsa");
            System.out.println("4. Rekap Penjualan Harian");
            System.out.println("0. Logout");
            int pilih = bacaInt("Pilih menu: ");

            switch (pilih) {
                case 1 -> tampilkanDaftarProduk();
                case 2 -> menuEditProduk();
                case 3 -> lihatPeringatan();
                case 4 -> tampilkanRekapHarian();
                case 0 -> {
                    System.out.println("Logout berhasil.");
                    return;
                }
                default -> System.out.println("Pilihan tidak valid.");
            }
        }
    }

    private void menuEditProduk() {
        while (true) {
            System.out.println("\n--- EDIT PRODUK ---");
            System.out.println("1. Tambah Produk Baru");
            System.out.println("2. Ubah Harga Produk");
            System.out.println("3. Tambah Stok Masuk");
            System.out.println("4. Hapus Produk");
            System.out.println("0. Kembali");
            int pilih = bacaInt("Pilih menu: ");

            switch (pilih) {
                case 1 -> tambahProdukBaru();
                case 2 -> ubahHargaProduk();
                case 3 -> tambahStokMasuk();
                case 4 -> hapusProduk();
                case 0 -> {
                    return;
                }
                default -> System.out.println("Pilihan tidak valid.");
            }
        }
    }

    private void tampilkanDaftarProduk() {
        System.out.println("\n=== DAFTAR PRODUK ===");
        System.out.printf("%-7s %-20s %-10s %-12s %-12s %-12s%n",
                "Kode", "Nama", "Kategori", "Harga", "Stok", "Info");
        System.out.println("----------------------------------------------------------------------------");
        for (Produk p : inventarisService.semuaProduk()) {
            String hargaLabel = p instanceof ProdukKiloan
                    ? String.format("Rp%,d/kg", p.getHarga())
                    : String.format("Rp%,d/pcs", p.getHarga());
            String stokLabel = p.getStok() + " " + p.satuan();
            String info = p instanceof ProdukKemasan pk
                    ? "Exp: " + pk.getTanggalKedaluwarsa()
                    : "-";
            System.out.printf("%-7s %-20s %-10s %-12s %-12s %-12s%n",
                    p.getKodeBarang(), p.getNama(), p.getKategori(), hargaLabel, stokLabel, info);
        }
    }

    private void buatTransaksi(Kasir kasir) {
        String noTrx = String.format("TRX-%03d", nomorUrutTransaksi++);
        Transaksi trx = new Transaksi(noTrx, kasir);

        tampilkanDaftarProduk();
        while (true) {
            System.out.print("\nMasukkan Kode Barang (atau 'selesai' untuk bayar): ");
            String kode = scanner.nextLine().trim();
            if (kode.equalsIgnoreCase("selesai")) {
                break;
            }
            try {
                Produk p = inventarisService.ambilProduk(kode);
                int jumlah = bacaInt("Jumlah (" + p.satuan() + "): ");
                trx.tambahItem(p, jumlah);
                System.out.println("Ditambahkan: " + p.getNama() + " (" + jumlah + " " + p.satuan() + ")");
            } catch (DataTidakDitemukanException | StokTidakCukupException | IllegalArgumentException e) {
                System.out.println("Gagal menambah item: " + e.getMessage());
            }
        }

        if (trx.getItems().isEmpty()) {
            System.out.println("Transaksi dibatalkan karena tidak ada item.");
            return;
        }

        int total = trx.hitungTotal();
        System.out.printf("\nTotal Belanja: Rp%,d%n", total);
        System.out.println("Pilih Metode Pembayaran: 1. Tunai | 2. QRIS");
        int metodePilih = bacaInt("Pilih: ");

        Pembayaran metode;
        if (metodePilih == 1) {
            int uang = bacaInt("Masukkan uang tunai: Rp");
            metode = new BayarTunai(uang);
        } else if (metodePilih == 2) {
            String ref = "QR-" + (System.currentTimeMillis() % 100000);
            metode = new BayarQRIS(ref);
        } else {
            System.out.println("Metode pembayaran tidak valid.");
            return;
        }

        try {
            transaksiService.checkout(trx, metode);
            System.out.println(trx.cetakNota());
        } catch (PembayaranGagalException | StokTidakCukupException e) {
            System.out.println("Pembayaran gagal: " + e.getMessage());
        }
    }

    private void tambahProdukBaru() {
        System.out.println("\nJenis Produk: 1. Kemasan (pcs) | 2. Kiloan (gram)");
        int jenis = bacaInt("Pilih: ");
        System.out.print("Kode Barang: ");
        String kode = scanner.nextLine().trim().toUpperCase();
        System.out.print("Nama Produk: ");
        String nama = scanner.nextLine().trim();
        System.out.print("Kategori: ");
        String kategori = scanner.nextLine().trim();
        int harga = bacaInt(jenis == 2 ? "Harga per kg: Rp" : "Harga per pcs: Rp");
        int stok = bacaInt(jenis == 2 ? "Stok awal (gram): " : "Stok awal (pcs): ");
        int stokMin = bacaInt(jenis == 2 ? "Stok minimum (gram): " : "Stok minimum (pcs): ");

        try {
            if (jenis == 1) {
                System.out.print("Tanggal Kedaluwarsa (YYYY-MM-DD): ");
                LocalDate exp = LocalDate.parse(scanner.nextLine().trim());
                inventarisService.tambahProduk(new ProdukKemasan(kode, nama, kategori, harga, stok, stokMin, exp));
            } else {
                inventarisService.tambahProduk(new ProdukKiloan(kode, nama, kategori, harga, stok, stokMin));
            }
            System.out.println("Produk berhasil ditambahkan.");
        } catch (DateTimeParseException | IllegalArgumentException e) {
            System.out.println("Gagal menambah produk: " + e.getMessage());
        }
    }

    private void ubahHargaProduk() {
        tampilkanDaftarProduk();
        System.out.print("Masukkan Kode Barang: ");
        String kode = scanner.nextLine().trim();
        int hargaBaru = bacaInt("Masukkan harga baru: Rp");
        try {
            inventarisService.ubahHarga(kode, hargaBaru);
            System.out.println("Harga produk " + kode.toUpperCase() + " berhasil diubah.");
        } catch (DataTidakDitemukanException | IllegalArgumentException e) {
            System.out.println("Gagal mengubah harga: " + e.getMessage());
        }
    }

    private void tambahStokMasuk() {
        tampilkanDaftarProduk();
        System.out.print("Masukkan Kode Barang: ");
        String kode = scanner.nextLine().trim();
        int tambahan = bacaInt("Jumlah stok masuk: ");
        try {
            inventarisService.tambahStok(kode, tambahan);
            Produk p = inventarisService.ambilProduk(kode);
            System.out.println("Stok " + p.getNama() + " sekarang: " + p.getStok() + " " + p.satuan());
        } catch (DataTidakDitemukanException | IllegalArgumentException e) {
            System.out.println("Gagal menambah stok: " + e.getMessage());
        }
    }

    private void hapusProduk() {
        tampilkanDaftarProduk();
        System.out.print("Masukkan Kode Barang yang akan dihapus: ");
        String kode = scanner.nextLine().trim();
        if (inventarisService.hapusProduk(kode)) {
            System.out.println("Produk " + kode.toUpperCase() + " berhasil dihapus.");
        } else {
            System.out.println("Produk tidak ditemukan.");
        }
    }

    private void lihatPeringatan() {
        System.out.println("\n=== PERINGATAN STOK & KEDALUWARSA ===");
        LocalDate hariIni = LocalDate.now();
        List<Produk> peringatan = inventarisService.daftarPeringatan(hariIni);
        if (peringatan.isEmpty()) {
            System.out.println("Semua stok dan tanggal kedaluwarsa aman.");
            return;
        }
        for (Produk p : peringatan) {
            System.out.print("- " + p.getKodeBarang() + " " + p.getNama() + " -> ");
            if (p.getStok() <= p.getStokMinimum()) {
                System.out.print("[Stok Menipis: " + p.getStok() + " " + p.satuan() + "] ");
            }
            if (p instanceof ProdukKemasan pk && pk.mendekatiKedaluwarsa(hariIni)) {
                System.out.print("[Mendekati/Lewat Kedaluwarsa: " + pk.getTanggalKedaluwarsa() + "]");
            }
            System.out.println();
        }
    }

    private void tampilkanRekapHarian() {
        System.out.println("\n=== REKAP PENJUALAN HARI INI ===");
        LocalDate hariIni = LocalDate.now();
        List<Transaksi> rekap = transaksiService.rekapHarian(hariIni);
        for (Transaksi t : rekap) {
            System.out.printf("- %s | Total: Rp%,d%n", t.getNoTransaksi(), t.hitungTotal());
        }
        System.out.println("----------------------------------");
        System.out.println("Jumlah Transaksi : " + rekap.size());
        System.out.printf("Total Omzet      : Rp%,d%n", transaksiService.totalOmzetHarian(hariIni));
    }

    private int bacaInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Input harus berupa angka!");
            }
        }
    }
}

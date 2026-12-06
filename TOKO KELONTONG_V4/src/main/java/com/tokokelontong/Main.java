package com.tokokelontong;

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
import com.tokokelontong.repository.InMemoryRepository;
import com.tokokelontong.repository.Repository;
import com.tokokelontong.service.InventarisService;
import com.tokokelontong.service.KasirService;
import com.tokokelontong.service.RekapService;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Kelas utama antarmuka konsol Sistem Kasir & Stok Toko Kelontong.
 */
public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final Repository<Pengguna, String> penggunaRepo =
            new InMemoryRepository<>("Pengguna", Pengguna::getUsername);
    private static final Repository<Produk, String> produkRepo =
            new InMemoryRepository<>("Produk", Produk::getKodeBarang);
    private static final Repository<Transaksi, String> transaksiRepo =
            new InMemoryRepository<>("Transaksi", Transaksi::getNoTransaksi);

    private static final InventarisService inventarisService = new InventarisService(produkRepo);
    private static final KasirService kasirService = new KasirService(transaksiRepo);
    private static final RekapService rekapService = new RekapService(transaksiRepo);

    public static void main(String[] args) {
        isiDataAwal();
        while (true) {
            System.out.println("\n=== SISTEM KASIR & STOK TOKO KELONTONG ===");
            System.out.println("1. Login\n0. Keluar");
            int pilih = bacaInt("Pilih menu: ");
            if (pilih == 0) {
                System.out.println("Terima kasih!");
                break;
            }
            if (pilih == 1) {
                Pengguna user = prosesLogin();
                if (user instanceof Kasir kasir) {
                    menuKasir(kasir);
                } else if (user instanceof PemilikToko) {
                    menuPemilik();
                }
            } else {
                System.out.println("Pilihan tidak valid.");
            }
        }
    }

    private static void isiDataAwal() {
        penggunaRepo.simpan(new Kasir("K01", "Budi (Kasir)", "kasir", "123"));
        penggunaRepo.simpan(new PemilikToko("P01", "Siti (Pemilik)", "pemilik", "123"));
        LocalDate hariIni = LocalDate.now();
        inventarisService.tambahProduk(new ProdukKemasan("BRG01", "Mi Instan", "Makanan", 3500, 50, 10, hariIni.plusMonths(6)));
        inventarisService.tambahProduk(new ProdukKemasan("BRG02", "Minyak Goreng 1L", "Sembako", 18000, 8, 10, hariIni.plusDays(5)));
        inventarisService.tambahProduk(new ProdukKemasan("BRG03", "Air Mineral 600ml", "Minuman", 4000, 30, 10, hariIni.plusMonths(12)));
        inventarisService.tambahProduk(new ProdukKiloan("BRG04", "Beras Premium", "Sembako", 15000, 10000, 2000));
        inventarisService.tambahProduk(new ProdukKiloan("BRG05", "Gula Pasir", "Sembako", 17000, 5000, 1000));
    }

    private static Pengguna prosesLogin() {
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();
        return penggunaRepo.cari(username)
                .filter(p -> p.login(username, password))
                .map(p -> {
                    System.out.println("Login berhasil! Selamat datang, " + p.getNama() + " [" + p.peran() + "]");
                    return p;
                })
                .orElseGet(() -> {
                    System.out.println("Username atau password salah.");
                    return null;
                });
    }

    private static void menuKasir(Kasir kasir) {
        while (true) {
            System.out.println("\n--- MENU KASIR ---");
            System.out.println("1. Lihat Daftar Produk\n2. Buat Transaksi Penjualan\n0. Logout");
            switch (bacaInt("Pilih menu: ")) {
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

    private static void menuPemilik() {
        while (true) {
            System.out.println("\n--- MENU PEMILIK TOKO ---");
            System.out.println("1. Lihat Daftar Produk\n2. Edit Produk\n3. Lihat Peringatan Stok & Kedaluwarsa\n4. Rekap Penjualan Harian\n0. Logout");
            switch (bacaInt("Pilih menu: ")) {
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

    private static void menuEditProduk() {
        while (true) {
            System.out.println("\n--- EDIT PRODUK ---");
            System.out.println("1. Tambah Produk Baru\n2. Ubah Harga Produk\n3. Tambah Stok Masuk\n4. Hapus Produk\n0. Kembali");
            switch (bacaInt("Pilih menu: ")) {
                case 1 -> tambahProdukBaru();
                case 2 -> ubahHargaProduk();
                case 3 -> tambahStokMasuk();
                case 4 -> hapusProduk();
                case 0 -> { return; }
                default -> System.out.println("Pilihan tidak valid.");
            }
        }
    }

    private static void tampilkanDaftarProduk() {
        System.out.println("\n=== DAFTAR PRODUK ===");
        System.out.printf("%-7s %-20s %-10s %-12s %-12s %-12s%n",
                "Kode", "Nama", "Kategori", "Harga", "Stok", "Info");
        System.out.println("----------------------------------------------------------------------------");
        for (Produk p : inventarisService.semuaProduk()) {
            String hargaLabel = p instanceof ProdukKiloan
                    ? String.format("Rp%,d/kg", p.getHarga())
                    : String.format("Rp%,d/pcs", p.getHarga());
            String info = p instanceof ProdukKemasan pk ? "Exp: " + pk.getTanggalKedaluwarsa() : "-";
            System.out.printf("%-7s %-20s %-10s %-12s %-12s %-12s%n",
                    p.getKodeBarang(), p.getNama(), p.getKategori(), hargaLabel, p.getStok() + " " + p.satuan(), info);
        }
    }

    private static void buatTransaksi(Kasir kasir) {
        Transaksi trx = kasirService.buatTransaksi(kasir);
        tampilkanDaftarProduk();
        isiKeranjang(trx);
        if (trx.getItems().isEmpty()) {
            System.out.println("Transaksi dibatalkan karena tidak ada item.");
            return;
        }
        int total = trx.hitungTotal();
        System.out.printf("\nTotal Belanja: Rp%,d%n", total);
        Pembayaran metode = pilihMetodePembayaran();
        if (metode == null) {
            return;
        }
        try {
            kasirService.prosesCheckout(trx, metode);
            System.out.println(trx.cetakNota());
        } catch (PembayaranGagalException | StokTidakCukupException e) {
            System.out.println("Ditangani: " + e.getMessage());
        }
    }

    private static void isiKeranjang(Transaksi trx) {
        while (true) {
            System.out.print("\nMasukkan Kode Barang (atau 'selesai' untuk bayar): ");
            String kode = scanner.nextLine().trim();
            if (kode.equalsIgnoreCase("selesai")) {
                break;
            }
            try {
                Produk p = inventarisService.ambilProduk(kode);
                int jumlah = bacaInt("Jumlah (" + p.satuan() + "): ");
                kasirService.tambahItem(trx, p, jumlah);
                System.out.println("Ditambahkan: " + p.getNama() + " (" + jumlah + " " + p.satuan() + ")");
            } catch (DataTidakDitemukanException | StokTidakCukupException | IllegalArgumentException e) {
                System.out.println("Ditangani: " + e.getMessage());
            }
        }
    }

    private static Pembayaran pilihMetodePembayaran() {
        System.out.println("Pilih Metode Pembayaran: 1. Tunai | 2. QRIS");
        int metode = bacaInt("Pilih: ");
        try {
            if (metode == 1) {
                return new BayarTunai(bacaInt("Masukkan uang tunai: Rp"));
            }
            if (metode == 2) {
                return new BayarQRIS("QR-" + (System.currentTimeMillis() % 100000));
            }
            System.out.println("Metode pembayaran tidak valid.");
        } catch (IllegalArgumentException e) {
            System.out.println("Ditangani: " + e.getMessage());
        }
        return null;
    }

    private static void tambahProdukBaru() {
        System.out.println("\nJenis Produk: 1. Kemasan (pcs) | 2. Kiloan (gram)");
        int jenis = bacaInt("Pilih: ");
        if (jenis != 1 && jenis != 2) {
            System.out.println("Jenis produk tidak valid (pilih 1 atau 2).");
            return;
        }
        System.out.print("Kode Barang: ");
        String kode = scanner.nextLine().trim();
        System.out.print("Nama Produk: ");
        String nama = scanner.nextLine().trim();
        System.out.print("Kategori: ");
        String kategori = scanner.nextLine().trim();
        int harga = bacaInt(jenis == 2 ? "Harga per kg: Rp" : "Harga per pcs: Rp");
        int stok = bacaInt(jenis == 2 ? "Stok awal (gram): " : "Stok awal (pcs): ");
        int stokMin = bacaInt(jenis == 2 ? "Stok minimum (gram): " : "Stok minimum (pcs): ");

        try {
            Produk produk = (jenis == 1)
                    ? new ProdukKemasan(kode, nama, kategori, harga, stok, stokMin, bacaTanggal("Tanggal Kedaluwarsa (YYYY-MM-DD): "))
                    : new ProdukKiloan(kode, nama, kategori, harga, stok, stokMin);
            inventarisService.tambahProduk(produk);
            System.out.println("Produk berhasil ditambahkan.");
        } catch (IllegalArgumentException | DateTimeParseException e) {
            System.out.println("Ditangani: Gagal menambah produk - " + e.getMessage());
        }
    }

    private static void ubahHargaProduk() {
        tampilkanDaftarProduk();
        System.out.print("Masukkan Kode Barang: ");
        String kode = scanner.nextLine().trim();
        int hargaBaru = bacaInt("Masukkan harga baru: Rp");
        try {
            inventarisService.ubahHarga(kode, hargaBaru);
            System.out.println("Harga produk " + kode.toUpperCase() + " berhasil diubah.");
        } catch (DataTidakDitemukanException | IllegalArgumentException e) {
            System.out.println("Ditangani: " + e.getMessage());
        }
    }

    private static void tambahStokMasuk() {
        tampilkanDaftarProduk();
        System.out.print("Masukkan Kode Barang: ");
        String kode = scanner.nextLine().trim();
        try {
            Produk p = inventarisService.ambilProduk(kode);
            int tambahan = bacaInt("Jumlah stok masuk (" + p.satuan() + "): ");
            inventarisService.tambahStokMasuk(kode, tambahan);
            System.out.println("Stok " + p.getNama() + " sekarang: " + p.getStok() + " " + p.satuan());
        } catch (DataTidakDitemukanException | IllegalArgumentException e) {
            System.out.println("Ditangani: " + e.getMessage());
        }
    }

    private static void hapusProduk() {
        tampilkanDaftarProduk();
        System.out.print("Masukkan Kode Barang yang akan dihapus: ");
        String kode = scanner.nextLine().trim();
        try {
            inventarisService.hapusProduk(kode);
            System.out.println("Produk " + kode.toUpperCase() + " berhasil dihapus.");
        } catch (DataTidakDitemukanException | IllegalArgumentException e) {
            System.out.println("Ditangani: " + e.getMessage());
        }
    }

    private static void lihatPeringatan() {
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

    private static void tampilkanRekapHarian() {
        System.out.println("\n=== REKAP PENJUALAN HARI INI ===");
        LocalDate hariIni = LocalDate.now();
        List<Transaksi> daftar = rekapService.transaksiLunasTanggal(hariIni);
        for (Transaksi t : daftar) {
            System.out.printf("- %s | Total: Rp%,d%n", t.getNoTransaksi(), t.hitungTotal());
        }
        System.out.println("----------------------------------");
        System.out.println("Jumlah Transaksi : " + daftar.size());
        System.out.printf("Total Omzet      : Rp%,d%n", rekapService.hitungOmzetTanggal(hariIni));
        Map<String, Integer> unitTerjual = rekapService.unitTerjualPerProduk(hariIni);
        if (!unitTerjual.isEmpty()) {
            System.out.println("Unit Terlaris    : " + unitTerjual);
        }
    }

    private static LocalDate bacaTanggal(String prompt) {
        System.out.print(prompt);
        return LocalDate.parse(scanner.nextLine().trim());
    }

    private static int bacaInt(String prompt) {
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

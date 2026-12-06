/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pjbl_rancangan_anjas;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/**
 * Titik masuk utama aplikasi kasir toko.
 * Menyediakan mode demo otomatis untuk simulasi alur PBO serta menu CLI
 * interaktif.
 * 
 * @author AnjasAnjasAnjas
 */
public class Main {

    private static final class KonteksToko {
        final InventarisToko inventaris;
        final PemilikToko pemilik;
        final Kasir kasir;
        final LaporanHarian laporan;

        KonteksToko(InventarisToko inventaris, PemilikToko pemilik,
                Kasir kasir, LaporanHarian laporan) {
            this.inventaris = inventaris;
            this.pemilik = pemilik;
            this.kasir = kasir;
            this.laporan = laporan;
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        KonteksToko konteksInteraktif = siapkanDataAwal();

        boolean berjalan = true;
        while (berjalan) {
            System.out.println("\n========================================");
            System.out.println("     SISTEM KASIR & INVENTARIS TOKO     ");
            System.out.println("========================================");
            System.out.println("1. Jalankan Demo Otomatis");
            System.out.println("2. Masuk ke Menu Interaktif");
            System.out.println("0. Keluar");

            int pilihan = bacaInt(scanner, "Pilih menu: ");
            switch (pilihan) {
                case 1 -> jalankanDemoOtomatis();
                case 2 -> jalankanMenuInteraktif(scanner, konteksInteraktif);
                case 0 -> {
                    System.out.println("Terima kasih telah menggunakan sistem kasir.");
                    berjalan = false;
                }
                default -> System.out.println("Pilihan tidak valid.");
            }
        }
    }

    private static KonteksToko siapkanDataAwal() {
        InventarisToko inventaris = new InventarisToko();
        inventaris.tambahProduk(new ProdukKemasan(
                "P01", "Indomie Goreng", 3500, 40, "8990001", LocalDate.now().plusMonths(6)));
        inventaris.tambahProduk(new ProdukKemasan(
                "P02", "Susu UHT 250ml", 6500, 20, "8990002", LocalDate.now().plusMonths(3)));
        inventaris.tambahProduk(new ProdukKemasan(
                "P03", "Roti Coklat (Exp)", 8000, 5, "8990003", LocalDate.now().minusDays(2)));
        inventaris.tambahProduk(new ProdukKiloan("K01", "Beras Premium", 15000, 25.0));
        inventaris.tambahProduk(new ProdukKiloan("K02", "Gula Pasir Curah", 17000, 12.5));

        PemilikToko pemilik = new PemilikToko("U01", "Anjas", "pemilik", "owner123", inventaris);
        Kasir kasir = new Kasir("U02", "Budi", "kasir", "kasir123", inventaris);
        LaporanHarian laporan = new LaporanHarian();
        return new KonteksToko(inventaris, pemilik, kasir, laporan);
    }

    /** Menjalankan skenario simulasi lengkap secara otomatis untuk demo PBO. */
    private static void jalankanDemoOtomatis() {
        KonteksToko ctx = siapkanDataAwal();
        System.out.println("\n--- [DEMO OTOMATIS DIMULAI] ---");

        // 1. Pemilik toko login, menambah produk baru, dan menambah stok
        System.out.println("Login Pemilik (" + ctx.pemilik.getUsername() + "): "
                + (ctx.pemilik.login("owner123") ? "BERHASIL" : "GAGAL"));
        ctx.pemilik.kelolaProduk(new ProdukKemasan(
                "P04", "Teh Botol 350ml", 5000, 10, "8990004", LocalDate.now().plusMonths(8)));
        ctx.pemilik.inputStokMasuk("P04", 5);
        System.out.println("Pemilik menambah produk P04 & stok masuk +5.");

        // 2. Kasir login dan membuat transaksi pertama (Tunai)
        System.out.println("\nLogin Kasir (" + ctx.kasir.getUsername() + "): "
                + (ctx.kasir.login("kasir123") ? "BERHASIL" : "GAGAL"));

        Transaksi trx1 = ctx.kasir.buatTransaksi();
        ctx.kasir.tambahBarang("P01", 4); // ProdukKemasan (bilangan bulat)
        ctx.kasir.tambahBarang("K01", 2.5); // ProdukKiloan (pecahan kg)

        // Demonstrasi validasi aturan bisnis
        cobaTambahGagal(ctx.kasir, "P01", 1.5, "jumlah pecahan pada produk kemasan");
        cobaTambahGagal(ctx.kasir, "P03", 1, "produk sudah kadaluarsa");

        // Pembayaran tunai kurang lalu berhasil
        boolean bayarKurang = ctx.kasir.selesaikanTransaksi(new BayarTunai(20000), ctx.laporan);
        System.out.println("Percobaan bayar tunai Rp20.000 (kurang): "
                + (bayarKurang ? "BERHASIL" : "DITOLAK"));

        if (ctx.kasir.selesaikanTransaksi(new BayarTunai(60000), ctx.laporan)) {
            System.out.println("\nPembayaran tunai Rp60.000 berhasil:");
            System.out.println(trx1.cetakStruk());
        }

        // 3. Transaksi kedua dengan metode QRIS (Strategy Pattern)
        Transaksi trx2 = ctx.kasir.buatTransaksi();
        ctx.kasir.tambahBarang("P02", 2);
        ctx.kasir.tambahBarang("K02", 1.2);
        if (ctx.kasir.selesaikanTransaksi(new BayarQris("QRIS-TOKO-01", "REF-20261125-002"), ctx.laporan)) {
            System.out.println("\nPembayaran QRIS berhasil:");
            System.out.println(trx2.cetakStruk());
        }

        // 4. Pemilik toko mengecek stok menipis dan melihat laporan harian
        System.out.println("\nProduk dengan stok <= 11:");
        tampilkanDaftarProduk(ctx.inventaris.cekStokMenipis(11));

        System.out.println("\nLaporan Harian dilihat oleh Pemilik Toko:");
        ctx.pemilik.lihatLaporan(ctx.laporan);
        System.out.println("--- [DEMO OTOMATIS SELESAI] ---");
    }

    private static void cobaTambahGagal(Kasir kasir, String idProduk, double jumlah, String alasan) {
        try {
            kasir.tambahBarang(idProduk, jumlah);
        } catch (RuntimeException e) {
            System.out.println("Validasi tertangkap (" + alasan + "): " + e.getMessage());
        }
    }

    private static void jalankanMenuInteraktif(Scanner scanner, KonteksToko ctx) {
        boolean aktif = true;
        while (aktif) {
            System.out.println("\n--- LOGIN PENGGUNA ---");
            System.out.println("Akun contoh -> Kasir: kasir / kasir123 | Pemilik: pemilik / owner123");
            System.out.println("1. Login sebagai Kasir");
            System.out.println("2. Login sebagai Pemilik Toko");
            System.out.println("0. Kembali ke Menu Utama");

            int pilihRole = bacaInt(scanner, "Pilih peran: ");
            switch (pilihRole) {
                case 1 -> {
                    if (prosesLogin(scanner, ctx.kasir)) {
                        menuKasir(scanner, ctx);
                    }
                }
                case 2 -> {
                    if (prosesLogin(scanner, ctx.pemilik)) {
                        menuPemilik(scanner, ctx);
                    }
                }
                case 0 -> aktif = false;
                default -> System.out.println("Pilihan tidak valid.");
            }
        }
    }

    private static boolean prosesLogin(Scanner scanner, Pengguna pengguna) {
        String username = bacaTeks(scanner, "Username: ");
        String password = bacaTeks(scanner, "Password: ");
        if (pengguna.getUsername().equals(username) && pengguna.login(password)) {
            System.out.println("Selamat datang, " + pengguna.getNama() + "!");
            return true;
        }
        System.out.println("Login gagal: username atau password salah.");
        return false;
    }

    private static void menuKasir(Scanner scanner, KonteksToko ctx) {
        boolean login = true;
        while (login) {
            System.out.println("\n--- MENU KASIR (" + ctx.kasir.getNama() + ") ---");
            System.out.println("1. Lihat Daftar Produk");
            System.out.println("2. Cari Produk");
            System.out.println("3. Buat Transaksi Baru");
            System.out.println("0. Logout");

            int pilihan = bacaInt(scanner, "Pilih menu: ");
            switch (pilihan) {
                case 1 -> tampilkanDaftarProduk(ctx.inventaris.getDaftarProduk());
                case 2 -> {
                    String kata = bacaTeks(scanner, "Kata kunci (nama/ID): ");
                    tampilkanDaftarProduk(ctx.inventaris.cariProduk(kata));
                }
                case 3 -> prosesTransaksiInteraktif(scanner, ctx);
                case 0 -> login = false;
                default -> System.out.println("Pilihan tidak valid.");
            }
        }
    }

    private static void prosesTransaksiInteraktif(Scanner scanner, KonteksToko ctx) {
        Transaksi trx = ctx.kasir.buatTransaksi();
        System.out.println("\nMemulai transaksi baru: " + trx.getIdTransaksi());
        tampilkanDaftarProduk(ctx.inventaris.getDaftarProduk());

        while (true) {
            String id = bacaTeks(scanner, "\nMasukkan ID produk ('selesai' untuk bayar, 'batal' untuk keluar): ");
            if (id.equalsIgnoreCase("batal")) {
                System.out.println("Transaksi dibatalkan.");
                return;
            }
            if (id.equalsIgnoreCase("selesai")) {
                if (trx.getDaftarItem().isEmpty()) {
                    System.out.println("Keranjang masih kosong.");
                    continue;
                }
                break;
            }

            double jumlah = bacaDouble(scanner, "Jumlah (buah / kg): ");
            try {
                ctx.kasir.tambahBarang(id, jumlah);
                System.out.printf("Item ditambahkan. Total sementara: Rp%,.0f%n", trx.getTotalBelanja());
            } catch (RuntimeException e) {
                System.out.println("Gagal menambah item: " + e.getMessage());
            }
        }

        System.out.printf("%nTotal yang harus dibayar: Rp%,.0f%n", trx.getTotalBelanja());
        while (!trx.isSelesai()) {
            System.out.println("Pilih Metode Pembayaran: 1. Tunai | 2. QRIS | 0. Batal");
            int metode = bacaInt(scanner, "Pilihan: ");
            Pembayaran pembayaran;
            switch (metode) {
                case 1 -> {
                    double uang = bacaDouble(scanner, "Masukkan nominal uang bayar: Rp");
                    pembayaran = new BayarTunai(uang);
                }
                case 2 -> {
                    String kodeQR = bacaTeks(scanner, "Masukkan kode QR: ");
                    String ref = bacaTeks(scanner, "Masukkan nomor referensi: ");
                    pembayaran = new BayarQris(kodeQR, ref);
                }
                case 0 -> {
                    System.out.println("Pembayaran dibatalkan.");
                    return;
                }
                default -> {
                    System.out.println("Pilihan metode tidak valid.");
                    continue;
                }
            }

            try {
                if (ctx.kasir.selesaikanTransaksi(pembayaran, ctx.laporan)) {
                    System.out.println("\nPembayaran berhasil!");
                    System.out.println(trx.cetakStruk());
                } else {
                    System.out.println("Pembayaran ditolak (nominal kurang atau verifikasi QRIS gagal). Silakan coba lagi.");
                }
            } catch (RuntimeException e) {
                System.out.println("Gagal memproses pembayaran: " + e.getMessage());
                return;
            }
        }
    }

    private static void menuPemilik(Scanner scanner, KonteksToko ctx) {
        boolean login = true;
        while (login) {
            System.out.println("\n--- MENU PEMILIK TOKO (" + ctx.pemilik.getNama() + ") ---");
            System.out.println("1. Lihat Daftar Produk");
            System.out.println("2. Tambah Produk Baru");
            System.out.println("3. Input Stok Masuk");
            System.out.println("4. Cek Stok Menipis");
            System.out.println("5. Lihat Laporan Harian");
            System.out.println("0. Logout");

            int pilihan = bacaInt(scanner, "Pilih menu: ");
            switch (pilihan) {
                case 1 -> tampilkanDaftarProduk(ctx.inventaris.getDaftarProduk());
                case 2 -> tambahProdukInteraktif(scanner, ctx.pemilik);
                case 3 -> {
                    String id = bacaTeks(scanner, "ID Produk: ");
                    double jumlah = bacaDouble(scanner, "Jumlah stok masuk: ");
                    try {
                        ctx.pemilik.inputStokMasuk(id, jumlah);
                        System.out.println("Stok berhasil ditambahkan.");
                    } catch (RuntimeException e) {
                        System.out.println("Gagal menambah stok: " + e.getMessage());
                    }
                }
                case 4 -> {
                    double batas = bacaDouble(scanner, "Batas stok minimal: ");
                    tampilkanDaftarProduk(ctx.inventaris.cekStokMenipis(batas));
                }
                case 5 -> ctx.pemilik.lihatLaporan(ctx.laporan);
                case 0 -> login = false;
                default -> System.out.println("Pilihan tidak valid.");
            }
        }
    }

    private static void tambahProdukInteraktif(Scanner scanner, PemilikToko pemilik) {
        System.out.println("Jenis Produk: 1. Kemasan | 2. Kiloan");
        int jenis = bacaInt(scanner, "Pilih jenis: ");
        if (jenis != 1 && jenis != 2) {
            System.out.println("Jenis produk tidak valid.");
            return;
        }

        String id = bacaTeks(scanner, "ID Produk: ");
        String nama = bacaTeks(scanner, "Nama Produk: ");
        double harga = bacaDouble(scanner, jenis == 1 ? "Harga satuan: Rp" : "Harga per kg: Rp");
        double stok = bacaDouble(scanner, jenis == 1 ? "Stok awal (buah): " : "Stok awal (kg): ");

        try {
            Produk produkBaru;
            if (jenis == 1) {
                String barcode = bacaTeks(scanner, "Barcode: ");
                LocalDate exp = bacaTanggal(scanner, "Tanggal kadaluarsa (yyyy-MM-dd): ");
                produkBaru = new ProdukKemasan(id, nama, harga, stok, barcode, exp);
            } else {
                produkBaru = new ProdukKiloan(id, nama, harga, stok);
            }
            pemilik.kelolaProduk(produkBaru);
            System.out.println("Produk berhasil ditambahkan ke inventaris.");
        } catch (RuntimeException e) {
            System.out.println("Gagal menambah produk: " + e.getMessage());
        }
    }

    private static void tampilkanDaftarProduk(List<Produk> daftar) {
        if (daftar.isEmpty()) {
            System.out.println("(Tidak ada produk untuk ditampilkan)");
            return;
        }
        System.out.println("----------------------------------------");
        for (Produk p : daftar) {
            String infoTambahan = "";
            if (p instanceof ProdukKemasan kemasan) {
                infoTambahan = " | Exp: " + kemasan.getKadaluarsa()
                        + (kemasan.cekKadaluarsa() ? " [KADALUARSA]" : "");
            } else if (p instanceof ProdukKiloan) {
                infoTambahan = " | /kg";
            }
            System.out.printf("%s | Harga: Rp%,.0f%s%n", p, p.getHarga(), infoTambahan);
        }
        System.out.println("----------------------------------------");
    }

    private static String bacaTeks(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return "";
            }
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("Input tidak boleh kosong.");
        }
    }

    private static int bacaInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return 0;
            }
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Masukkan angka bulat yang valid.");
            }
        }
    }

    private static double bacaDouble(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return 0;
            }
            String input = scanner.nextLine().trim().replace(',', '.');
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("Masukkan angka desimal yang valid.");
            }
        }
    }

    private static LocalDate bacaTanggal(Scanner scanner, String prompt) {
        while (true) {
            String input = bacaTeks(scanner, prompt);
            try {
                return LocalDate.parse(input);
            } catch (DateTimeParseException e) {
                System.out.println("Format tanggal salah. Gunakan yyyy-MM-dd (contoh: 2027-05-30).");
            }
        }
    }
}

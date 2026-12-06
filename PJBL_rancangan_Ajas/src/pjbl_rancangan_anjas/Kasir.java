/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pjbl_rancangan_anjas;

/**
 * Kasir = pengguna yang melayani pembeli.
 * "extends Pengguna" = PEWARISAN: Kasir otomatis punya idPengguna, nama,
 * username, dan method login() tanpa perlu menulis ulang.
 * @author AnjasAnjasAnjas
 */
public class Kasir extends Pengguna {

    private final InventarisToko inventaris;
    private Transaksi transaksiAktif;
    private int nomorUrutTransaksi = 1;

    public Kasir(String id, String nama, String username, String password) {
        this(id, nama, username, password, null);
    }

    public Kasir(String id, String nama, String username, String password,
                 InventarisToko inventaris) {
        super(id, nama, username, password);
        this.inventaris = inventaris;
    }

    /** Membuat transaksi baru dengan ID otomatis (TRX-001, TRX-002, dst). */
    public Transaksi buatTransaksi() {
        String idOtomatis = String.format("TRX-%03d", nomorUrutTransaksi++);
        return buatTransaksi(idOtomatis);
    }

    /** Membuat transaksi baru dengan ID tertentu dan menjadikannya transaksi aktif. */
    public Transaksi buatTransaksi(String idTransaksi) {
        this.transaksiAktif = new Transaksi(idTransaksi);
        return this.transaksiAktif;
    }

    /** Menambahkan barang ke transaksi aktif berdasarkan ID produk dari inventaris. */
    public void tambahBarang(String idProduk, double jumlah) {
        if (inventaris == null) {
            throw new IllegalStateException("Inventaris toko belum terhubung ke kasir");
        }
        Produk produk = inventaris.ambilById(idProduk);
        if (produk == null) {
            throw new IllegalArgumentException("Produk tidak ditemukan: " + idProduk);
        }
        tambahBarang(produk, jumlah);
    }

    /** Menambahkan objek Produk ke transaksi aktif. */
    public void tambahBarang(Produk produk, double jumlah) {
        pastikanAdaTransaksiAktif();
        transaksiAktif.tambahItem(produk, jumlah);
    }

    /** Memproses pembayaran transaksi aktif dan mencatatnya ke laporan jika berhasil. */
    public boolean selesaikanTransaksi(Pembayaran metode, LaporanHarian laporan) {
        pastikanAdaTransaksiAktif();
        boolean berhasil = transaksiAktif.prosesPembayaran(metode);
        if (berhasil && laporan != null) {
            laporan.catatTransaksi(transaksiAktif);
        }
        return berhasil;
    }

    private void pastikanAdaTransaksiAktif() {
        if (transaksiAktif == null) {
            throw new IllegalStateException("Belum ada transaksi aktif. Buat transaksi terlebih dahulu.");
        }
    }

    public Transaksi getTransaksiAktif() {
        return transaksiAktif;
    }

    public InventarisToko getInventaris() {
        return inventaris;
    }
}

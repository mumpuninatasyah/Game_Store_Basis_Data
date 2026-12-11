package com.putrinatasyah;

import com.putrinatasyah.config.MongoConfig;
import com.putrinatasyah.service.*;
import org.bson.Document;
import java.util.Scanner;

public class App {
    static VoucherService voucherSvc = new VoucherService();
    static RefundService refundSvc = new RefundService();
    static Scanner sc = new Scanner(System.in);
    static AuthService auth = new AuthService();
    static GameService gameSvc = new GameService();
    static KeranjangService keranjangSvc = new KeranjangService();
    static LeaderboardService lb = new LeaderboardService();
    static TransaksiService transaksiSvc = new TransaksiService();

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n=== GAME STORE ===");
            System.out.println("1. Masuk sebagai Pengguna");
            System.out.println("2. Masuk sebagai Developer");
            System.out.println("3. Daftar akun baru");
            System.out.println("0. Keluar");
            System.out.print("Pilih: ");
            String p = sc.nextLine();

            if (p.equals("3")) {
               System.out.print("Daftar sebagai (Pengguna(1), Developer(2)): ");
               String r = sc.nextLine();
               String roleBaru = r.equals("2") ? "developer" : "pengguna";
               System.out.print("Nama: ");
               String namaBaru = sc.nextLine();
               System.out.print("Email: ");
               String emailBaru = sc.nextLine();
               System.out.print("Password: ");
               String pwBaru = sc.nextLine();

               String genderBaru = "";
            if (roleBaru.equals("pengguna")) {
               System.out.print("Gender (Laki-laki/Perempuan/Rahasia): ");
               genderBaru = sc.nextLine();
                }

               System.out.print("No. telepon: ");
               String telpBaru = sc.nextLine();
            try{
                String idBaru = auth.register(roleBaru, namaBaru, emailBaru,
                                 pwBaru, genderBaru, telpBaru);
                                 System.out.println("Akun berhasil dibuat! ID kamu: " +idBaru +" Silakan masuk.");
             } catch (IllegalArgumentException e) {
                System.out.println("Gagal: " + e.getMessage());}
                continue;
             }

            if (p.equals("0")) { MongoConfig.close(); return; }
            if (!p.equals("1") && !p.equals("2")) {
                System.out.println("Pilihan tidak valid!");
                continue;
            }

            String role = p.equals("1") ? "pengguna" : "developer";
            System.out.print("ID: ");
            String id = sc.nextLine();
            System.out.print("Password: ");
            String pw = sc.nextLine();

            Document user = auth.login(role, id, pw);
            if (user == null) {
                System.out.println("ID atau password salah.");
                continue;
            }
            System.out.println("Selamat datang, " + user.getString("nama") + "!");

            if (role.equals("pengguna")) menuPengguna(id);
            else menuDeveloper(id);
        }
    }

    static void menuPengguna(String idPengguna) {
        while (true) {
            System.out.println("\n--- MENU PENGGUNA ---");
            System.out.println("1. Lihat daftar game");
            System.out.println("2. Tambah game ke keranjang");
            System.out.println("3. Lihat keranjang");
            System.out.println("4. Hapus game dari keranjang");
            System.out.println("5. Leaderboard terlaris");
            System.out.println("6. Lihat voucher saya");
            System.out.println("7. Tukar koin dengan voucher");
            System.out.println("8. Ajukan refund");
            System.out.println("9. Leaderboard trending");
            System.out.println("10. Leaderboard rilisan baru");
            System.out.println("11. Leaderboard hidden gems");
            System.out.println("12. Checkout Keranjang Saya");
            System.out.println("13. Bayar transaksi");
            System.out.println("14. Lihat transaksi");
            System.out.println("0. Logout");
            System.out.print("Pilih: ");

            switch (sc.nextLine()) {
                case "1": tampilGame(gameSvc.semua()); break;
                case "2":
                    System.out.print("ID game: ");
                    String g = sc.nextLine();
                    System.out.print("Jumlah: ");
                    int qty = Integer.parseInt(sc.nextLine());
                    keranjangSvc.tambah(idPengguna, g, qty);
                    System.out.println("Ditambahkan ke keranjang!");
                    break;
                case "3":
                    for (Document d : keranjangSvc.aktif(idPengguna))
                        System.out.println(d.getString("id_game") + " x" + d.get("quantity"));
                    break;
                case "4":
                    System.out.print("ID game yang dihapus: ");
                    String h = sc.nextLine();
                    System.out.println(keranjangSvc.hapus(idPengguna, h)
                            ? "Dihapus dari keranjang." : "Tidak ditemukan.");
                    break;
                case "5":
                    System.out.println("=== TOP 10 TERLARIS ===");
                    int no = 1;
                    for (Document d : lb.terlaris()) {
                        Document gm = (Document) d.get("g");
                        System.out.println(no++ + ". " + gm.getString("judul_game")
                                + " - " + d.get("total") + " terjual");
                    }
                    break;
                case "6": 
                    for (Document d : voucherSvc.milik(idPengguna)) {
                        System.out.println(d.getString("id_voucher") + " | "
                            + d.get("nilai_potongan") + " | "
                            + d.get("koin_ditukar") + " koin | "
                            + d.get("masa_berlaku") + " | "
                            + d.getString("status"));
                    }
                    break;

                case "7":
                    System.out.print("Jumlah koin yang ditukar: ");
                    int koin = Integer.parseInt(sc.nextLine());
                    String hasil = voucherSvc.tukar(idPengguna, koin);
                    System.out.println(hasil == null
                            ? "Penukaran koin berhasil!" : "Penukaran koin gagal " + hasil);
                    break;

                case "8": ajukanRefund(idPengguna); break;
                case "9": tampilTrending(); break;
                case "10": tampilRilisanBaru(); break;
                case "11": tampilHiddenGems(); break;
                case "12":
                   try {
                   Document hasilCo = transaksiSvc.checkout(idPengguna);
                   System.out.println("Checkout berhasil! ID transaksi: " + hasilCo.getString("id")
                      + " | Total: Rp" + hasilCo.get("total") + " | Status: Menunggu");
                    } catch (IllegalArgumentException e) {
                   System.out.println("Gagal: " + e.getMessage());
                   }
                   break;
                case "13":
                   System.out.print("ID transaksi yang dibayar: ");
                   String idBayar = sc.nextLine();
                   System.out.println(transaksiSvc.bayar(idBayar, idPengguna)
                    ? "Pembayaran berhasil, status Lunas. Koin ditambahkan."
                    : "Tidak ditemukan / sudah dibayar.");
                    break;
                case "14":
                   for (Document t : transaksiSvc.milikPengguna(idPengguna))
                   System.out.println(t.getString("id_transaction") + " | Rp" + t.get("unit_price")
                   + " | " + t.getString("status_pembayaran"));
                break;
                case "0": return;
                default: System.out.println("Pilihan tidak valid!");
            }
        }
    }

    static void menuDeveloper(String idDev) {
        while (true) {
            System.out.println("\n--- MENU DEVELOPER ---");
            System.out.println("1. Tambah game");
            System.out.println("2. Lihat game saya");
            System.out.println("3. Ubah judul game");
            System.out.println("4. Hapus game");
            System.out.println("5. Laporan penjualan game saya");
            System.out.println("0. Logout");
            System.out.print("Pilih: ");

            switch (sc.nextLine()) {
                case "1":
                    System.out.print("ID genre (misal G001): ");
                    String genre = sc.nextLine();

                    System.out.print("Judul: ");
                    String judul = sc.nextLine();

                    String idBaru = gameSvc.tambah(genre, idDev, judul);

                    System.out.println("Game berhasil ditambahkan!");
                    System.out.println("ID Game: " + idBaru);
                    break;
                case "2": tampilGame(gameSvc.milikDeveloper(idDev)); break;
                case "3":
                    System.out.print("ID game: ");
                    String u = sc.nextLine();
                    System.out.print("Judul baru: ");
                    String jb = sc.nextLine();
                    System.out.println(gameSvc.ubahJudul(u, idDev, jb)
                            ? "Berhasil diubah!" : "Game tidak ditemukan / bukan milikmu.");
                    break;
                case "4":
                    System.out.print("ID game yang dihapus: ");
                    String d = sc.nextLine();
                    System.out.println(gameSvc.hapus(d, idDev)
                            ? "Berhasil dihapus!" : "Game tidak ditemukan / bukan milikmu.");
                    break;
                case "5":
                    System.out.println("=== PENJUALAN GAME SAYA ===");
                    for (Document r : lb.penjualanDeveloper(idDev))
                        System.out.println(r.getString("_id") + " - " + r.get("total") + " terjual");
                    break;
                case "0": return;
                default: System.out.println("Pilihan tidak valid!");
            }
        }
    }

    static void tampilGame(java.util.List<Document> list) {
        for (Document d : list)
            System.out.println(d.getString("id_game") + " | "
                    + d.getString("judul_game") + " | genre " + d.getString("id_genre"));
    }

    static void ajukanRefund(String idPengguna) {
        System.out.print("ID transaksi: ");
        String trx = sc.nextLine();
        System.out.print("ID game: ");
        String game = sc.nextLine();
        System.out.print("Alasan: ");
        String alasan = sc.nextLine();

        String err = refundSvc.ajukan(idPengguna, trx, game, alasan);
        System.out.println(err == null ? "Refund berhasil diajukan." : "Gagal: " + err);
    }

    static void tampilTrending() {
        System.out.println("=== TRENDING (14 HARI TERAKHIR) ===");
        int no = 1;
        for (Document d : lb.trending()) {
            Document gm = (Document) d.get("g");
            System.out.println(no++ + ". " + gm.getString("judul_game")
                    + " - " + d.get("total") + " terjual");
        }
        if (no == 1) System.out.println("Belum ada data.");
    }

    static void tampilRilisanBaru() {
        System.out.println("=== RILISAN BARU (30 HARI) ===");
        int no = 1;
        for (Document d : lb.rilisanBaru())
            System.out.println(no++ + ". " + d.getString("_id")
                    + " - " + d.get("total") + " terjual");
        if (no == 1) System.out.println("Belum ada data.");
    }

    static void tampilHiddenGems() {
        System.out.println("=== HIDDEN GEMS ===");
        int no = 1;
        for (Document d : lb.hiddenGems()) {
            Document gm = (Document) d.get("g");
            double rating = ((Number) d.get("rata_rating")).doubleValue();
            System.out.println(no++ + ". " + gm.getString("judul_game")
                    + " | rating " + String.format("%.1f", rating)
                    + " | terjual " + d.get("total_terjual"));
        }
        if (no == 1) System.out.println("Belum ada data.");
    }
}

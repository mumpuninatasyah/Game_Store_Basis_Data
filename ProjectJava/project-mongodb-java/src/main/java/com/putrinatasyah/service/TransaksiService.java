package com.putrinatasyah.service;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.Updates;
import com.mongodb.client.model.Sorts;
import com.putrinatasyah.config.MongoConfig;
import org.bson.Document;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class TransaksiService {
    private final MongoCollection<Document> col =
            MongoConfig.getDatabase().getCollection("transaksi");
    private final MongoCollection<Document> detail =
            MongoConfig.getDatabase().getCollection("detail_transaksi");

    public void tambah(String id, String idPengguna, String metode,
                       int harga, String idGame, int qty) {
        col.insertOne(new Document("id_transaction", id)
                .append("id_pengguna", idPengguna)
                .append("id_metode_pembayaran", metode)
                .append("unit_price", harga)
                .append("status_pembayaran", "Menunggu"));
        detail.insertOne(new Document("id_transaction", id)
                .append("id_game", idGame)
                .append("quantity_transaction", qty)
                .append("tanggal_transaksi", new Date()));
    }

    public List<Document> milikPengguna(String idPengguna) {
        return col.find(Filters.eq("id_pengguna", idPengguna)).into(new ArrayList<>());
    }

    public boolean bayar(String id, String idPengguna) {
        Document t = col.findOneAndUpdate(
                Filters.and(Filters.eq("id_transaction", id),
                            Filters.eq("id_pengguna", idPengguna),
                            Filters.eq("status_pembayaran", "Menunggu")),
                Updates.set("status_pembayaran", "Lunas"));
        if (t == null) return false;

        int koin = ((Number) t.get("unit_price")).intValue() / 1000;
        MongoConfig.getDatabase().getCollection("pengguna").updateOne(Filters.eq("id_pengguna", idPengguna),
                Updates.inc("saldo_koin", koin));
        return true;
    }

    public boolean batalkan(String id, String idPengguna) {
        boolean ok = col.deleteOne(
                Filters.and(Filters.eq("id_transaction", id),
                            Filters.eq("id_pengguna", idPengguna),
                            Filters.eq("status_pembayaran", "Menunggu")))
                .getDeletedCount() > 0;
        if (ok) detail.deleteMany(Filters.eq("id_transaction", id));
        return ok;
    }

    public Document checkout(String idPengguna) {
        var db = MongoConfig.getDatabase();
        MongoCollection<Document> keranjang = db.getCollection("keranjang");
        MongoCollection<Document> platform = db.getCollection("platform");
        MongoCollection<Document> metode = db.getCollection("metode_pembayaran");

        var filterKeranjang = Filters.and(Filters.eq("id_pengguna", idPengguna),
                                          Filters.eq("is_deleted", 0));
        List<Document> items = keranjang.find(filterKeranjang).into(new ArrayList<>());
        if (items.isEmpty()) throw new IllegalArgumentException("Keranjang kosong.");

        Document mp = metode.find(Filters.eq("id_pengguna", idPengguna)).first();
        if (mp == null) throw new IllegalArgumentException("Pengguna belum punya metode pembayaran.");

        Document terakhir = col.find().sort(Sorts.descending("id_transaction")).first();
        int n = (terakhir == null) ? 0
                : Integer.parseInt(terakhir.getString("id_transaction").substring(1));
        String idTrx = String.format("T%03d", n + 1);

        int total = 0;
        List<Document> detailBaru = new ArrayList<>();
        for (Document it : items) {
            String idGame = it.getString("id_game");
            Document pf = platform.find(Filters.eq("id_game", idGame)).first();
            if (pf == null) throw new IllegalArgumentException("Harga game " + idGame + " tidak ditemukan.");
            int qty = ((Number) it.get("quantity")).intValue();
            total += ((Number) pf.get("price")).intValue() * qty;
            detailBaru.add(new Document("id_transaction", idTrx)
                    .append("id_game", idGame)
                    .append("quantity_transaction", qty)
                    .append("tanggal_transaksi", new Date()));
        }

        col.insertOne(new Document("id_transaction", idTrx)
                .append("id_pengguna", idPengguna)
                .append("id_metode_pembayaran", mp.getString("id_metode_pembayaran"))
                .append("unit_price", total)
                .append("status_pembayaran", "Menunggu")
                .append("id_voucher", null)
                .append("potongan_voucher", 0));
        detail.insertMany(detailBaru);
        keranjang.updateMany(filterKeranjang, Updates.set("is_deleted", 1));

        return new Document("id", idTrx).append("total", total);
    }
}
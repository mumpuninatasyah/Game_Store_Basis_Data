package com.putrinatasyah.service;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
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
}
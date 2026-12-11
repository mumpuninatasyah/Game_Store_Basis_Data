package com.putrinatasyah.service;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.putrinatasyah.config.MongoConfig;
import org.bson.Document;
import java.util.Date;

public class RefundService {
    private final MongoCollection<Document> col =
            MongoConfig.getDatabase().getCollection("refund");
    private final MongoCollection<Document> transaksi =
            MongoConfig.getDatabase().getCollection("transaksi");
    private final MongoCollection<Document> detail =
            MongoConfig.getDatabase().getCollection("detail_transaksi");

    public String ajukan(String idPengguna, String idTrx, String idGame, String alasan) {
        Document t = transaksi.find(Filters.and(
                Filters.eq("id_transaction", idTrx),
                Filters.eq("id_pengguna", idPengguna))).first();
        if (t == null) return "Transaksi tidak ditemukan / bukan milikmu.";
        if (!"Lunas".equals(t.getString("status_pembayaran")))
            return "Hanya transaksi Lunas yang bisa direfund.";

        Document d = detail.find(Filters.and(
                Filters.eq("id_transaction", idTrx),
                Filters.eq("id_game", idGame))).first();
        if (d == null) return "Game tidak ada di transaksi itu.";

        long hari = (System.currentTimeMillis() - d.getDate("tanggal_transaksi").getTime())
                / (24L * 60 * 60 * 1000);
        if (hari > 14) return "Refund maksimal 14 hari setelah pembelian (sudah " + hari + " hari).";

        if (col.find(Filters.and(Filters.eq("id_transaction", idTrx),
                                 Filters.eq("id_game", idGame))).first() != null)
            return "Refund untuk game ini sudah pernah diajukan.";

        String id = String.format("R%03d", col.countDocuments() + 1);
        col.insertOne(new Document("id_refund", id)
                .append("id_pengguna", idPengguna)
                .append("id_transaction", idTrx)
                .append("id_game", idGame)
                .append("alasan", alasan)
                .append("status", "diajukan")
                .append("tanggal_pengajuan", new Date())
                .append("tanggal_proses", null)
                .append("jumlah_dikembalikan", 0));
        return null;
    }
}
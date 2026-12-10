package com.putrinatasyah.service;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.putrinatasyah.config.MongoConfig;
import org.bson.Document;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class VoucherService {
    private final MongoCollection<Document> col =
            MongoConfig.getDatabase().getCollection("voucher");
    private final MongoCollection<Document> pengguna =
            MongoConfig.getDatabase().getCollection("pengguna");

    public List<Document> milik(String idPengguna) {
        return col.find(Filters.eq("id_pengguna", idPengguna)).into(new ArrayList<>());
    }

    public String tukar(String idPengguna, int koin) {
        if (koin <= 0) return "Jumlah koin harus lebih dari 0.";

        Document u = pengguna.findOneAndUpdate(
                Filters.and(Filters.eq("id_pengguna", idPengguna),
                            Filters.gte("saldo_koin", koin)),
                Updates.inc("saldo_koin", -koin));
        if (u == null) return "Saldo koin tidak cukup.";

        String id = String.format("V%03d", col.countDocuments() + 1);
        col.insertOne(new Document("id_voucher", id)
                .append("id_pengguna", idPengguna)
                .append("nilai_potongan", koin * 100)
                .append("koin_ditukar", koin)
                .append("masa_berlaku", new Date(System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000))
                .append("status", "aktif"));
        return null;
    }
}
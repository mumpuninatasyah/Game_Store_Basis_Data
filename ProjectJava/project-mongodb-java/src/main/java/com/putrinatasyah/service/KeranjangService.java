package com.putrinatasyah.service;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.putrinatasyah.config.MongoConfig;
import org.bson.Document;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class KeranjangService {
    private final MongoCollection<Document> col =
            MongoConfig.getDatabase().getCollection("keranjang");

    public void tambah(String idPengguna, String idGame, int qty) {
        col.insertOne(new Document("id_pengguna", idPengguna)
                .append("id_game", idGame)
                .append("quantity", qty)
                .append("added_at", new Date())
                .append("is_deleted", 0));
    }

    public List<Document> aktif(String idPengguna) {
        return col.find(Filters.and(Filters.eq("id_pengguna", idPengguna),
                                    Filters.eq("is_deleted", 0)))
                .into(new ArrayList<>());
    }

    public boolean hapus(String idPengguna, String idGame) {
        return col.updateOne(
                Filters.and(Filters.eq("id_pengguna", idPengguna),
                            Filters.eq("id_game", idGame),
                            Filters.eq("is_deleted", 0)),
                Updates.set("is_deleted", 1)).getMatchedCount() > 0;
    }
}
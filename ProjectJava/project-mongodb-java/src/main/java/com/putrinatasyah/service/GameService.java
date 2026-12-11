package com.putrinatasyah.service;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.Filters;
import com.putrinatasyah.config.MongoConfig;
import org.bson.Document;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class GameService {
    private final MongoCollection<Document> col =
            MongoConfig.getDatabase().getCollection("game");

    public List<Document> semua() {
        return col.find().into(new ArrayList<>());
    }

    public List<Document> milikDeveloper(String idDev) {
        return col.find(Filters.eq("id_developer", idDev)).into(new ArrayList<>());
    }

    public String tambah(String idGenre, String idDev, String judul) {
    String idGame = generateIdGame();

    col.insertOne(new Document("id_game", idGame)
            .append("id_genre", idGenre)
            .append("id_developer", idDev)
            .append("judul_game", judul)
            .append("tahun_rilis", new Date()));

    return idGame;
  }

    public boolean ubahJudul(String idGame, String idDev, String judulBaru) {
        return col.updateOne(
                Filters.and(Filters.eq("id_game", idGame), Filters.eq("id_developer", idDev)),
                Updates.set("judul_game", judulBaru)).getMatchedCount() > 0;
    }

    public boolean hapus(String idGame, String idDev) {
        return col.deleteOne(
                Filters.and(Filters.eq("id_game", idGame), Filters.eq("id_developer", idDev)))
                .getDeletedCount() > 0;
    }

    private String generateIdGame() {
    Document terakhir = col.find()
            .sort(Sorts.descending("id_game"))
            .first();

    int nomor = 0;

    if (terakhir != null) {
        String idTerakhir = terakhir.getString("id_game");
        nomor = Integer.parseInt(idTerakhir.substring(2));
    }

    return String.format("GM%03d", nomor + 1);

}
    public int ambilHarga(String idGame) {
        Document data = MongoConfig.getDatabase().getCollection("platform")
            .find(Filters.eq("id_game", idGame)).first();
        if (data == null) throw new IllegalArgumentException("Harga game tidak ditemukan!");
        return ((Number) data.get("price")).intValue();
        }

}
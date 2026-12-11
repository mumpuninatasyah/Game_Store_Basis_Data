package com.putrinatasyah.service;

import com.mongodb.client.model.*;
import com.putrinatasyah.config.MongoConfig;
import org.bson.Document;
import org.bson.conversions.Bson;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

public class LeaderboardService {

    public List<Document> terlaris() {
        return MongoConfig.getDatabase().getCollection("detail_transaksi")
                .aggregate(Arrays.asList(
                        Aggregates.group("$id_game",
                                Accumulators.sum("total", "$quantity_transaction")),
                        Aggregates.sort(Sorts.descending("total")),
                        Aggregates.limit(10),
                        Aggregates.lookup("game", "_id", "id_game", "g"),
                        Aggregates.unwind("$g")
                )).into(new ArrayList<>());
    }

    public List<Document> penjualanDeveloper(String idDev) {
        return MongoConfig.getDatabase().getCollection("detail_transaksi")
                .aggregate(Arrays.asList(
                        Aggregates.lookup("game", "id_game", "id_game", "g"),
                        Aggregates.unwind("$g"),
                        Aggregates.match(Filters.eq("g.id_developer", idDev)),
                        Aggregates.group("$g.judul_game",
                                Accumulators.sum("total", "$quantity_transaction")),
                        Aggregates.sort(Sorts.descending("total"))
                )).into(new ArrayList<>());
    }

        private static Date hariLalu(int hari) {
        return new Date(System.currentTimeMillis() - hari * 24L * 60 * 60 * 1000);
    }

    public List<Document> trending() {
        return MongoConfig.getDatabase().getCollection("detail_transaksi")
                .aggregate(Arrays.asList(
                        Aggregates.match(Filters.gte("tanggal_transaksi", hariLalu(14))),
                        Aggregates.group("$id_game",
                                Accumulators.sum("total", "$quantity_transaction")),
                        Aggregates.sort(Sorts.descending("total")),
                        Aggregates.limit(10),
                        Aggregates.lookup("game", "_id", "id_game", "g"),
                        Aggregates.unwind("$g")
                )).into(new ArrayList<>());
    }

    public List<Document> rilisanBaru() {
        return MongoConfig.getDatabase().getCollection("detail_transaksi")
                .aggregate(Arrays.asList(
                        Aggregates.lookup("game", "id_game", "id_game", "g"),
                        Aggregates.unwind("$g"),
                        Aggregates.match(Filters.gte("g.tahun_rilis", hariLalu(30))),
                        Aggregates.group("$g.judul_game",
                                Accumulators.sum("total", "$quantity_transaction")),
                        Aggregates.sort(Sorts.descending("total")),
                        Aggregates.limit(10)
                )).into(new ArrayList<>());
    }

    public List<Document> hiddenGems() {
        List<Bson> pipeline = Arrays.asList(
                Aggregates.group("$id_game",
                        Accumulators.avg("rata_rating", "$rating"),
                        Accumulators.sum("jumlah_review", 1)),
                Aggregates.match(Filters.gte("rata_rating", 4.5)),
                Aggregates.lookup("detail_transaksi", "_id", "id_game", "jual"),
                Document.parse("{ $addFields: { total_terjual: { $sum: '$jual.quantity_transaction' } } }"),
                Aggregates.match(Filters.lte("total_terjual", 2)),
                Aggregates.lookup("game", "_id", "id_game", "g"),
                Aggregates.unwind("$g"),
                Aggregates.sort(Sorts.descending("rata_rating"))
        );
        return MongoConfig.getDatabase().getCollection("review")
                .aggregate(pipeline).into(new ArrayList<>());
    }
}
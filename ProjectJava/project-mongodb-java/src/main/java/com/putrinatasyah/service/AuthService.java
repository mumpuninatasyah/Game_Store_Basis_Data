package com.putrinatasyah.service;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import com.putrinatasyah.config.MongoConfig;
import org.bson.Document;

public class AuthService {

    public Document login(String role, String id, String password) {
        String col = role.equals("developer") ? "developer" : "pengguna";
        String idField = role.equals("developer") ? "id_developer" : "id_pengguna";
        return MongoConfig.getDatabase().getCollection(col)
                .find(Filters.and(Filters.eq(idField, id),
                                  Filters.eq("password", password)))
                .first();
    }

    private String buatIdBaru(MongoCollection<Document> koleksi, String idField, String prefix) {
        Document terakhir = koleksi.find().sort(Sorts.descending(idField)).first();
        if (terakhir == null) return prefix + "001";
        int angka = Integer.parseInt(terakhir.getString(idField).substring(prefix.length()));
        return String.format("%s%03d", prefix, angka + 1);
    }

    public String register(String role, String nama, String email,
                           String password, String gender, String telp) {
        String col = role.equals("developer") ? "developer" : "pengguna";
        String idField = role.equals("developer") ? "id_developer" : "id_pengguna";
        String prefix = role.equals("developer") ? "D" : "P";
        MongoCollection<Document> koleksi = MongoConfig.getDatabase().getCollection(col);

        if (koleksi.find(Filters.eq("alamat_email", email)).first() != null)
            throw new IllegalArgumentException("Email sudah terdaftar.");

        String idBaru = buatIdBaru(koleksi, idField, prefix);

        Document user = new Document(idField, idBaru)
                .append("nama", nama)
                .append("alamat_email", email)
                .append("password", password)
                .append("no_telepon", telp);

        if (role.equals("pengguna")) {
            if (!gender.equals("Laki-laki") && !gender.equals("Perempuan") && !gender.equals("Rahasia"))
                throw new IllegalArgumentException("Gender harus Laki-laki, Perempuan, atau Rahasia.");
            user.append("gender", gender).append("saldo_koin", 0);
        }

        koleksi.insertOne(user);
        return idBaru;
    }
}
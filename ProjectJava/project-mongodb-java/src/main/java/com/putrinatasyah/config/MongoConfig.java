package com.putrinatasyah.config;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

public class MongoConfig {
    private static final MongoClient client =
            MongoClients.create("mongodb://localhost:27017");

    public static MongoDatabase getDatabase() {
        return client.getDatabase("game_store");
    }

    public static void close() {
        client.close();
    }
}

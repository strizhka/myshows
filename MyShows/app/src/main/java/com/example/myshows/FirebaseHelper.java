package com.example.myshows;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.util.HashMap;
import java.util.Map;

public class FirebaseHelper {
    DatabaseReference database;

    public FirebaseHelper() {
        database = FirebaseDatabase.getInstance().getReference("favorites");
    }

    public void addFavorite(MovieEntity movie) {
        String key = database.push().getKey();
        Map<String, Object> data = new HashMap<>();
        data.put("title", movie.title);
        data.put("description", movie.description);
        assert key != null;
        database.child(key).setValue(data);
    }

    public void deleteFavorite(String key) {
        database.child(key).removeValue();
    }

    public DatabaseReference getDatabaseReference() {
        return database;
    }

    // Для чтения: Use ValueEventListener in Activity
}

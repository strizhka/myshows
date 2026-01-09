package com.example.myshows;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.os.Bundle;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

public class FavoritesActivity extends AppCompatActivity {

    private RecyclerView recyclerFavorites;
    private MovieAdapter adapter;
    private List<MovieEntity> favoritesList;
    private FirebaseHelper firebaseHelper;

    private MovieAdapter.OnMovieClickListener listener = new MovieAdapter.OnMovieClickListener() {
        @Override
        public void onMovieClick(MovieEntity movie) {
            firebaseHelper.deleteFavorite(movie.title);
            Toast.makeText(FavoritesActivity.this, "Удалено: " + movie.title, Toast.LENGTH_SHORT).show();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        recyclerFavorites = findViewById(R.id.recycler_favorites);
        recyclerFavorites.setLayoutManager(new LinearLayoutManager(this));

        favoritesList = new ArrayList<>();
        adapter = new MovieAdapter(favoritesList, listener);
        recyclerFavorites.setAdapter(adapter);

        firebaseHelper = new FirebaseHelper();

        loadFavorites();
    }

    private void loadFavorites() {
        firebaseHelper.getDatabaseReference().addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                favoritesList.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    MovieEntity movie = child.getValue(MovieEntity.class);
                    if (movie != null) {
                        favoritesList.add(movie);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(FavoritesActivity.this, "Ошибка загрузки", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
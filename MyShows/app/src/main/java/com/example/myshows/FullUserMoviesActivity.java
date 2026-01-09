package com.example.myshows;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class FullUserMoviesActivity extends AppCompatActivity {

    private FirebaseFirestore firestore;
    private String userId = "123"; // временно, пока нет FirebaseAuth

    private RecyclerView recyclerView;
    private MovieAdapter adapter;

    private int status; // 1 — буду смотреть, 2 — смотрел

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_full_user_movies);

        firestore = FirebaseFirestore.getInstance();
        status = getIntent().getIntExtra("status", 0);

        initViews();
        loadUserMovies();
    }

    private void initViews() {
        TextView title = findViewById(R.id.text_title);
        ImageButton back = findViewById(R.id.button_back);

        recyclerView = findViewById(R.id.recycler_movies);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new MovieAdapter(new ArrayList<>(), movie -> {
            Intent intent = new Intent(this, DetailActivity.class);
            intent.putExtra("movie_title", movie.title);
            intent.putExtra("movie_description", movie.description);
            intent.putExtra("movie_poster_url", movie.posterUrl);
            intent.putExtra("movie_year", movie.year);
            intent.putExtra("movie_originalTitle", movie.originalTitle);
            intent.putExtra("movie_external_id", movie.externalId);
            intent.putExtra("movie_ratingKinopoisk", movie.ratingKinopoisk);
            startActivity(intent);
        });

        recyclerView.setAdapter(adapter);

        back.setOnClickListener(v -> finish());

        if (status == 1) {
            title.setText("Буду смотреть");
        } else if (status == 2) {
            title.setText("Посмотрел");
        } else {
            title.setText("Мои фильмы");
        }
    }

    // --------------------------------------------------
    // ЗАГРУЗКА ФИЛЬМОВ ПОЛЬЗОВАТЕЛЯ
    // --------------------------------------------------

    private void loadUserMovies() {
        firestore.collection("users")
                .document(userId)
                .collection("userMovies")
                .whereEqualTo("status", status)
                .get()
                .addOnSuccessListener(snapshot -> {

                    List<Integer> ids = new ArrayList<>();

                    for (QueryDocumentSnapshot doc : snapshot) {
                        Long id = doc.getLong("externalId");
                        if (id != null) {
                            ids.add(id.intValue());
                        }
                    }

                    if (ids.isEmpty()) {
                        adapter.updateMovies(new ArrayList<>());
                        return;
                    }

                    loadMoviesByIds(ids);
                });
    }

    private void loadMoviesByIds(List<Integer> ids) {
        List<MovieEntity> result = new ArrayList<>();

        // Firestore whereIn максимум 10
        List<List<Integer>> chunks = splitToChunks(ids, 10);

        for (List<Integer> chunk : chunks) {
            firestore.collection("movies")
                    .whereIn("externalId", chunk)
                    .get()
                    .addOnSuccessListener(snapshot -> {
                        for (QueryDocumentSnapshot doc : snapshot) {
                            MovieEntity movie = doc.toObject(MovieEntity.class);
                            if (movie != null) {
                                result.add(movie);
                            }
                        }
                        adapter.updateMovies(result);
                    });
        }
    }

    private List<List<Integer>> splitToChunks(List<Integer> list, int size) {
        List<List<Integer>> chunks = new ArrayList<>();
        for (int i = 0; i < list.size(); i += size) {
            chunks.add(list.subList(i, Math.min(list.size(), i + size)));
        }
        return chunks;
    }
}


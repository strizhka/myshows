package com.example.myshows;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ProfileFragment extends Fragment {

    private FirebaseFirestore firestore;
    private String userId = "123";

    private ImageView avatar;
    private TextView textUsername;
    private TextView textStats;
    private TextView textPercent;
    private ProgressBar progressBar;

    private RecyclerView recyclerFavorites;
    private MovieAdapter favoritesAdapter;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        firestore = FirebaseFirestore.getInstance();

        bindViews(view);
        setupFavorites();
        loadUserInfo();
        loadStatsAndFavorites();

        return view;
    }

    private void bindViews(View view) {
        avatar = view.findViewById(R.id.image_avatar);
        textUsername = view.findViewById(R.id.text_username);
        textStats = view.findViewById(R.id.text_stats);
        textPercent = view.findViewById(R.id.text_percent);
        progressBar = view.findViewById(R.id.progress_watched);
        recyclerFavorites = view.findViewById(R.id.recycler_favorites);
    }

    private void setupFavorites() {
        favoritesAdapter = new MovieAdapter(new ArrayList<>(), movie -> {
            Intent intent = new Intent(requireContext(), DetailActivity.class);
            intent.putExtra("movie_title", movie.title);
            intent.putExtra("movie_description", movie.description);
            intent.putExtra("movie_poster_url", movie.posterUrl);
            intent.putExtra("movie_year", movie.year);
            intent.putExtra("movie_originalTitle", movie.originalTitle);
            intent.putExtra("movie_external_id", movie.externalId);
            intent.putExtra("movie_ratingKinopoisk", movie.ratingKinopoisk);
            startActivity(intent);
        });

        recyclerFavorites.setLayoutManager(
                new LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        );
        recyclerFavorites.setAdapter(favoritesAdapter);
    }

    private void loadUserInfo() {
        firestore.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener(doc -> {
                    String username = doc.getString("username");
                    String avatarUrl = doc.getString("avatarUrl");

                    textUsername.setText(username != null ? username : "Пользователь");

                    if (avatarUrl != null) {
                        Glide.with(this)
                                .load(avatarUrl)
                                .circleCrop()
                                .into(avatar);
                    }
                });
    }

    private void loadStatsAndFavorites() {
        firestore.collection("users")
                .document(userId)
                .collection("userMovies")
                .get()
                .addOnSuccessListener(snapshot -> {

                    int watched = 0;
                    int planned = 0;
                    List<Integer> favoriteIds = new ArrayList<>();

                    for (QueryDocumentSnapshot doc : snapshot) {
                        Long status = doc.getLong("status");
                        Long rating = doc.getLong("rating");
                        Long externalId = doc.getLong("externalId");

                        if (status != null) {
                            if (status == 2) {
                                watched++;
                                if (rating != null && rating == 5 && externalId != null) {
                                    favoriteIds.add(externalId.intValue());
                                }
                            }
                            else if (status == 1) planned++;
                        }

//                        if (rating != null && rating == 5 && externalId != null) {
//                            favoriteIds.add(externalId.intValue());
//                        }
                    }

                    updateProgress(watched, watched + planned);

                    loadMovies(favoriteIds);
                });
    }

    private void updateProgress(int watched, int total) {
        progressBar.setMax(Math.max(total, 1));
        progressBar.setProgress(watched);

        int percent = total == 0 ? 0 : (watched * 100 / total);

        textStats.setText("Посмотрено " + watched + " из " + total);
        textPercent.setText(percent + "%");
    }

    private void loadMovies(List<Integer> ids) {
        firestore.collection("movies")
                .whereIn("externalId", ids.subList(0, Math.min(ids.size(), 10)))
                .get()
                .addOnSuccessListener(snapshot -> {

                    List<MovieEntity> movies = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshot) {
                        MovieEntity movie = doc.toObject(MovieEntity.class);
                        if (movie != null) movies.add(movie);
                    }

                    if (movies.size() > 5) {
                        movies = movies.subList(0, 5);
                    }
                        favoritesAdapter.updateMovies(movies);
                });
    }
    private void loadFavoriteMovies(List<Integer> favoriteIds) {
        if (favoriteIds.isEmpty()) {
            favoritesAdapter.updateMovies(new ArrayList<>());
            return;
        }

        firestore.collection("movies")
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<MovieEntity> result = new ArrayList<>();

                    for (QueryDocumentSnapshot doc : snapshot) {
                        MovieEntity movie = doc.toObject(MovieEntity.class);
                        if (favoriteIds.contains(movie.externalId)) {
                            result.add(movie);
                        }
                    }

                    favoritesAdapter.updateMovies(result);
                });
    }

}

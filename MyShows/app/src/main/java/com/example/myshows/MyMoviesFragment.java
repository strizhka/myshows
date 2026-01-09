package com.example.myshows;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class MyMoviesFragment extends Fragment {

    private FirebaseFirestore firestore;
    private String userId = "123";

    private RecyclerView rvPlanned;
    private RecyclerView rvWatched;

    private MovieAdapter plannedAdapter;
    private MovieAdapter watchedAdapter;

    private TextView textPlannedCount;
    private TextView textWatchedCount;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        View view = inflater.inflate(R.layout.fragment_favorites, container, false);

        firestore = FirebaseFirestore.getInstance();

        initViews(view);
        loadSection(1);
        loadSection(2);

        return view;
    }

    private void initViews(View view) {
        rvPlanned = view.findViewById(R.id.recycler_planned);
        rvWatched = view.findViewById(R.id.recycler_watched);

        textPlannedCount = view.findViewById(R.id.text_planned_count);
        textWatchedCount = view.findViewById(R.id.text_watched_count);

        rvPlanned.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvWatched.setLayoutManager(new LinearLayoutManager(requireContext()));

        plannedAdapter = createAdapter();
        watchedAdapter = createAdapter();

        rvPlanned.setAdapter(plannedAdapter);
        rvWatched.setAdapter(watchedAdapter);

        view.findViewById(R.id.button_planned_all).setOnClickListener(v ->
                openFullList(1)
        );

        view.findViewById(R.id.button_watched_all).setOnClickListener(v ->
                openFullList(2)
        );
    }

    private MovieAdapter createAdapter() {
        return new MovieAdapter(new ArrayList<>(), movie -> {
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
    }

    private void loadSection(int status) {
        firestore.collection("users")
                .document(userId)
                .collection("userMovies")
                .whereEqualTo("status", status)
                .get()
                .addOnSuccessListener(snapshot -> {

                    List<Integer> ids = new ArrayList<>();

                    for (QueryDocumentSnapshot doc : snapshot) {
                        Long id = doc.getLong("externalId");
                        if (id != null) ids.add(id.intValue());
                    }

                    if (status == 1) {
                        textPlannedCount.setText(String.valueOf(ids.size()));
                    } else {
                        textWatchedCount.setText(String.valueOf(ids.size()));
                    }

                    if (ids.isEmpty()) {
                        if (status == 1) plannedAdapter.updateMovies(new ArrayList<>());
                        else watchedAdapter.updateMovies(new ArrayList<>());
                        return;
                    }

                    loadMovies(ids, status);
                });
    }

    private void loadMovies(List<Integer> ids, int status) {
        firestore.collection("movies")
                .whereIn("externalId", ids.subList(0, Math.min(ids.size(), 10)))
                .get()
                .addOnSuccessListener(snapshot -> {

                    List<MovieEntity> movies = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshot) {
                        MovieEntity movie = doc.toObject(MovieEntity.class);
                        if (movie != null) movies.add(movie);
                    }

                    // показываем только первые 5
                    if (movies.size() > 5) {
                        movies = movies.subList(0, 5);
                    }

                    if (status == 1) {
                        plannedAdapter.updateMovies(movies);
                    } else {
                        watchedAdapter.updateMovies(movies);
                    }
                });
    }

    private void openFullList(int status) {
        Intent intent = new Intent(requireContext(), FullUserMoviesActivity.class);
        intent.putExtra("status", status);
        startActivity(intent);
    }
}

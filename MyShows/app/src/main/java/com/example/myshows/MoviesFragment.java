package com.example.myshows;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class MoviesFragment extends Fragment {

    private EditText editSearch;
    private RecyclerView recyclerMovies;
    private MovieAdapter adapter;
    private FirebaseFirestore firestore;
    private ListenerRegistration listener;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_movies, container, false);

        firestore = FirebaseFirestore.getInstance();

        editSearch = view.findViewById(R.id.edit_search);
        recyclerMovies = view.findViewById(R.id.recycler_movies);

        recyclerMovies.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new MovieAdapter(new ArrayList<>(), movie -> {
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
        recyclerMovies.setAdapter(adapter);

        loadMovies();

        editSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchMovies(s.toString().trim());
            }
        });

        return view;
    }

    private void loadMovies() {
        var movies = firestore.collection("movies");
        listener = movies
                .orderBy("externalId", Query.Direction.ASCENDING)
                .addSnapshotListener((snapshot, error) -> handleResult(snapshot, error));
    }

    private void searchMovies(String search) {
        if (search.isEmpty()) {
            loadMovies();
            return;
        }

        String query = search.toLowerCase().trim();
        boolean isRussian = containsCyrillic(query);

        firestore.collection("movies")
                .orderBy("externalId")
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot == null || snapshot.isEmpty()) {
                        adapter.updateMovies(new ArrayList<>());
                        return;
                    }
                    List<MovieEntity> result = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        MovieEntity movie = doc.toObject(MovieEntity.class);
                        if (movie == null) continue;

                        String fieldToSearch;

                        if (isRussian) {
                            fieldToSearch = movie.title_ru_lowercase;
                        } else {
                            fieldToSearch = movie.title_en_lowercase;
                        }

                        if (fieldToSearch == null) continue;

                        if (fieldToSearch.contains(query)) {
                            result.add(movie);
                        }
                    }
                    adapter.updateMovies(result);
                });
    }

    private void handleResult(@Nullable QuerySnapshot snapshot, @Nullable FirebaseFirestoreException error) {
        if (error != null || snapshot == null || snapshot.isEmpty()) {
            adapter.updateMovies(new ArrayList<>());
            return;
        }

        List<MovieEntity> list = new ArrayList<>();
        for (DocumentSnapshot doc : snapshot.getDocuments()) {
            MovieEntity movie = doc.toObject(MovieEntity.class);
            if (movie != null) list.add(movie);
        }
        adapter.updateMovies(list);
        if (list.isEmpty())
        {
            // тост уведомление что фильм не найден
        }
    }

    private boolean containsCyrillic(String text) {
        return text.matches(".*[а-яА-ЯёЁ].*");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (listener != null) listener.remove();
    }
}

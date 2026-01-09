package com.example.myshows;

import android.annotation.SuppressLint;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.google.android.material.imageview.ShapeableImageView;

import java.util.List;

public class MovieAdapter extends RecyclerView.Adapter<MovieAdapter.MovieViewHolder> {

    private List<MovieEntity> movies;
    private OnMovieClickListener listener;

    public interface OnMovieClickListener {
        void onMovieClick(MovieEntity movie);
    }

    public MovieAdapter(List<MovieEntity> movies, OnMovieClickListener listener) {
        this.movies = movies;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MovieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_movie, parent, false);
        return new MovieViewHolder(view);
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onBindViewHolder(@NonNull MovieViewHolder holder, int position) {
        MovieEntity movie = movies.get(position);
        holder.title.setText(movie.title);
        holder.kp_rating.setText(movie.ratingKinopoisk.toString());
        holder.imbd_rating.setText(movie.ratingImdb.toString());
        if (!TextUtils.isEmpty(movie.posterUrlPreview)) {
            Glide.with(holder.itemView)
                    .load(movie.posterUrlPreview)
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .centerCrop()
                    .into(holder.poster);
        }
        holder.itemView.setOnClickListener(v -> listener.onMovieClick(movie));
    }

    @Override
    public int getItemCount() {
        return movies.size();
    }

    public void updateMovies(List<MovieEntity> newMovies) {
        movies = newMovies;
        notifyDataSetChanged();
    }

    static class MovieViewHolder extends RecyclerView.ViewHolder {
        TextView title;
        ShapeableImageView poster;
        TextView imbd_rating;
        TextView kp_rating;

        public MovieViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.text_movie_title);
            poster = itemView.findViewById(R.id.movie_poster_preview);
            imbd_rating = itemView.findViewById(R.id.imbd_rating);
            kp_rating = itemView.findViewById(R.id.kp_rating);
        }
    }
}

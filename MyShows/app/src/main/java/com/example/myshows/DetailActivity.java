package com.example.myshows;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class DetailActivity extends AppCompatActivity {

    private static final String TAG = "DetailActivity";
    private static final String CHANNEL_ID = "favorite_movies_channel";
    private static final int NOTIFICATION_ID = 1001;
    private ImageView[] stars;
    private int currentRating = 0;
    private int currentStatus = 0;
    private FirebaseFirestore firestore;
    private String userId;
    private int movieExternalId;
    private RadioGroup statusGroup;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        firestore = FirebaseFirestore.getInstance();

        userId = String.valueOf(123);

        movieExternalId = getIntent().getIntExtra("movie_external_id", 0);

        initViews();
        initStars();
        loadUserMovieData();
    }

    private void initViews() {
        TextView textTitle = findViewById(R.id.text_movie_title);
        TextView textDescription = findViewById(R.id.text_movie_description);
        TextView textTitleOrig = findViewById(R.id.text_movie_title_eng);
        TextView textRatingKinopoisk = findViewById(R.id.text_rating_value);

        ImageView moviePoster = findViewById(R.id.movie_poster);
        ImageView bgBlur = findViewById(R.id.bg_blur);

        ImageButton buttonReturn = findViewById(R.id.button_return_to_prev);
        buttonReturn.setOnClickListener(v -> finish());

        statusGroup = findViewById(R.id.watch_status_group);

        String title = getIntent().getStringExtra("movie_title");
        String description = getIntent().getStringExtra("movie_description");
        String posterUrl = getIntent().getStringExtra("movie_poster_url");
        String titleEng = getIntent().getStringExtra("movie_originalTitle");
        String ratingKp = String.valueOf(getIntent().getDoubleExtra("movie_ratingKinopoisk", 0));
        int year = getIntent().getIntExtra("movie_year", 0);

        if (!TextUtils.isEmpty(titleEng)) {
            textTitleOrig.setText(year > 0 ? titleEng + " (" + year + ")" : titleEng);
        }

        textTitle.setText(title != null ? title : "Без названия");
        textDescription.setText(description != null ? description : "Нет описания");

        textRatingKinopoisk.setText(ratingKp);

        if (!TextUtils.isEmpty(posterUrl)) {
            Glide.with(this)
                    .load(posterUrl)
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .centerCrop()
                    .into(moviePoster);

            Glide.with(this)
                    .load(posterUrl)
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .centerCrop()
                    .into(bgBlur);
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            bgBlur.setRenderEffect(
                    RenderEffect.createBlurEffect(40f, 40f, Shader.TileMode.CLAMP)
            );
        }
    }
    private void setupStatusListener() {
        statusGroup.setOnCheckedChangeListener((group, checkedId) -> {
            int newStatus = mapStatusFromView(checkedId);

            String statusText;
            if (newStatus == 2)
                statusText = "Посмотрел";
            else if (newStatus == 1)
                statusText = "Буду смотреть";
            else
                statusText = "Не смотрел";

            Toast.makeText(this, "Статус изменён на: " + statusText, Toast.LENGTH_SHORT).show();

            if (newStatus != currentStatus) {
                currentStatus = newStatus;
                updateField("status", currentStatus);
                checkAndNotifyFavorite();
            }
        });
    }

    private void initStars() {
        stars = new ImageView[]{
                findViewById(R.id.star_1),
                findViewById(R.id.star_2),
                findViewById(R.id.star_3),
                findViewById(R.id.star_4),
                findViewById(R.id.star_5)
        };

        for (int i = 0; i < stars.length; i++) {
            final int rating = i + 1;
            stars[i].setOnClickListener(v -> {
                setStars(rating);
                if (currentRating != rating) {
                    currentRating = rating;
                    updateField("rating", rating);

                    checkAndNotifyFavorite();
                }
            });
        }

        setStars(0);
    }

    private void checkAndNotifyFavorite() {
        if (currentRating == 5 && currentStatus == 2) {
            showFavoriteNotification();
        }
    }

    private void showFavoriteNotification() {
        createNotificationChannel();

        String title = getIntent().getStringExtra("movie_title");
        if (TextUtils.isEmpty(title)) title = "Фильм";

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.star)
                .setContentTitle("Добавлено в избранное!")
                .setContentText(title + " теперь в вашем списке любимого кино")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);

        NotificationManager notificationManager =
                (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        notificationManager.notify(NOTIFICATION_ID, builder.build());
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Избранные фильмы",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            channel.setDescription("Уведомления когда фильм добавляется в избранное");

            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }
    private void setStars(int rating) {
        for (int i = 0; i < stars.length; i++) {
            stars[i].setImageResource(
                    i < rating ? R.drawable.star : R.drawable.star_empty
            );
        }
    }

    private void loadUserMovieData() {
        firestore.collection("users")
                .document(userId)
                .collection("userMovies")
                .document(String.valueOf(movieExternalId))
                .get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists()) {
                        createEmptyUserMovie();
                        currentRating = 0;
                        currentStatus = 0;
                        setStars(0);
                        applyStatus(0);
                    } else {
                        Long rating = doc.getLong("rating");
                        Long status = doc.getLong("status");

                        if (rating != null) {
                            currentRating = rating.intValue();
                            setStars(currentRating);
                        }

                        if (status != null) {
                            currentStatus = status.intValue();
                            applyStatus(currentStatus);
                        }
                    }

                    setupStatusListener();
                });
    }

    private void createEmptyUserMovie() {
        Map<String, Object> data = new HashMap<>();
        data.put("externalId", movieExternalId);
        data.put("rating", 0);
        data.put("status", 0);
        data.put("favorite", false);

        firestore.collection("users")
                .document(userId)
                .collection("userMovies")
                .document(String.valueOf(movieExternalId))
                .set(data);
    }

    private void updateField(String field, Object value) {
        firestore.collection("users")
                .document(userId)
                .collection("userMovies")
                .document(String.valueOf(movieExternalId))
                .update(field, value);
    }

    private int mapStatusFromView(int checkedId) {
        if (checkedId == R.id.status_watched) return 2;
        if (checkedId == R.id.status_planned) return 1;
        return 0;
    }

    private void applyStatus(int status) {
        if (status == 2) statusGroup.check(R.id.status_watched);
        else if (status == 1) statusGroup.check(R.id.status_planned);
        else statusGroup.check(R.id.status_not_watched);
    }
}

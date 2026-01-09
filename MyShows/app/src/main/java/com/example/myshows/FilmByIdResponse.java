package com.example.myshows;

import com.google.gson.annotations.SerializedName;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class FilmByIdResponse {

    @SerializedName("kinopoiskId")
    public int kinopoiskId;

    @SerializedName("kinopoiskHDId")
    public String kinopoiskHDId;

    @SerializedName("imdbId")
    public String imdbId;

    @SerializedName("nameRu")
    public String nameRu;

    @SerializedName("nameEn")
    public String nameEn;

    @SerializedName("nameOriginal")
    public String nameOriginal;

    @SerializedName("posterUrl")
    public String posterUrl;

    @SerializedName("posterUrlPreview")
    public String posterUrlPreview;

    @SerializedName("coverUrl")
    public String coverUrl;

    @SerializedName("logoUrl")
    public String logoUrl;

    @SerializedName("reviewsCount")
    public Integer reviewsCount;

    @SerializedName("ratingGoodReview")
    public Double ratingGoodReview;

    @SerializedName("ratingGoodReviewVoteCount")
    public Integer ratingGoodReviewVoteCount;

    @SerializedName("ratingKinopoisk")
    public Double ratingKinopoisk;

    @SerializedName("ratingKinopoiskVoteCount")
    public Integer ratingKinopoiskVoteCount;

    @SerializedName("ratingImdb")
    public Double ratingImdb;

    @SerializedName("ratingImdbVoteCount")
    public Integer ratingImdbVoteCount;

    @SerializedName("ratingFilmCritics")
    public Double ratingFilmCritics;

    @SerializedName("ratingFilmCriticsVoteCount")
    public Integer ratingFilmCriticsVoteCount;

    @SerializedName("ratingAwait")
    public Double ratingAwait;

    @SerializedName("ratingAwaitCount")
    public Integer ratingAwaitCount;

    @SerializedName("ratingRfCritics")
    public Double ratingRfCritics;

    @SerializedName("ratingRfCriticsVoteCount")
    public Integer ratingRfCriticsVoteCount;

    @SerializedName("webUrl")
    public String webUrl;

    @SerializedName("year")
    public Integer year;

    @SerializedName("filmLength")
    public Integer filmLength;

    @SerializedName("slogan")
    public String slogan;

    @SerializedName("description")
    public String description;

    @SerializedName("shortDescription")
    public String shortDescription;

    @SerializedName("editorAnnotation")
    public String editorAnnotation;

    @SerializedName("isTicketsAvailable")
    public Boolean isTicketsAvailable;

    @SerializedName("productionStatus")
    public String productionStatus;

    @SerializedName("type")
    public String type;

    @SerializedName("ratingMpaa")
    public String ratingMpaa;

    @SerializedName("ratingAgeLimits")
    public String ratingAgeLimits;

    @SerializedName("hasImax")
    public Boolean hasImax;

    @SerializedName("has3D")
    public Boolean has3D;

    @SerializedName("lastSync")
    public String lastSync;

    @SerializedName("countries")
    public List<CountryDto> countries;

    @SerializedName("genres")
    public List<GenreDto> genres;

    @SerializedName("startYear")
    public Integer startYear;

    @SerializedName("endYear")
    public Integer endYear;

    @SerializedName("serial")
    public Boolean serial;

    @SerializedName("shortFilm")
    public Boolean shortFilm;

    @SerializedName("completed")
    public Boolean completed;
}

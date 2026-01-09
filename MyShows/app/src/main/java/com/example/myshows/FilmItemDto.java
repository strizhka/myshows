package com.example.myshows;

import java.util.List;

public class FilmItemDto {

    public int kinopoiskId;

    public String imdbId;
    public String description;
    public String nameRu;
    public String nameEn;
    public String nameOriginal;

    public List<CountryDto> countries;
    public List<GenreDto> genres;

    public Double ratingKinopoisk;
    public Double ratingImdb;

    public Integer year;

    public String type;

    public String posterUrl;
    public String posterUrlPreview;
}


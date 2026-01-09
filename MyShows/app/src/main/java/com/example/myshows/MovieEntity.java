package com.example.myshows;

import java.util.List;

public class MovieEntity {

    public int externalId;
    public String title;
    public String title_ru_lowercase;
    public String originalTitle;
    public String title_en_lowercase;
    public String description;
    public Integer year;
    public Double ratingKinopoisk;
    public Double ratingImdb;
    public List<String> genres;
    public List<String> countries;
    public String posterUrl;
    public String posterUrlPreview;
    public String type;
    public long updatedAt;

    public MovieEntity() {}
}


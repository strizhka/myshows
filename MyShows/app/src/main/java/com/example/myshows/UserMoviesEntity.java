package com.example.myshows;

public class UserMoviesEntity {

    public int externalId;
    public int rating;
    public int status;
    public boolean favorite;

    public UserMoviesEntity() {}

    public UserMoviesEntity(int externalId, int rating, int status, boolean favorite) {
        this.externalId = externalId;
        this.rating = rating;
        this.status = status;
        this.favorite = favorite;
    }
}


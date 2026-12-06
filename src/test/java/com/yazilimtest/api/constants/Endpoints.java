package com.yazilimtest.api.constants;

/**
 * Servis uc noktalari (endpoint) tek yerde tutulur.
 * Bir URL degisirse sadece burasi guncellenir (DRY prensibi).
 */
public final class Endpoints {

    private Endpoints() {
    }

    public static final String POSTS = "/posts";
    public static final String POST_BY_ID = "/posts/{id}";
    public static final String POST_COMMENTS = "/posts/{id}/comments";
    public static final String USERS = "/users";
    public static final String USER_BY_ID = "/users/{id}";
}

package com.yazilimtest.api.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Objects;

/**
 * /posts kaynagini temsil eden POJO (Plain Old Java Object).
 * <p>
 * Rest Assured, Jackson sayesinde bu nesneyi otomatik olarak JSON'a cevirir
 * (serialization - request body) ve gelen JSON'u bu nesneye donusturur
 * (deserialization - response body).
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class Post {

    private Integer id;
    private Integer userId;
    private String title;
    private String body;

    public Post() {
        // Jackson icin bos constructor
    }

    public Post(Integer userId, String title, String body) {
        this.userId = userId;
        this.title = title;
        this.body = body;
    }

    public static Builder builder() {
        return new Builder();
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Post post)) return false;
        return Objects.equals(id, post.id)
                && Objects.equals(userId, post.userId)
                && Objects.equals(title, post.title)
                && Objects.equals(body, post.body);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, userId, title, body);
    }

    @Override
    public String toString() {
        return "Post{id=" + id + ", userId=" + userId + ", title='" + title + "', body='" + body + "'}";
    }

    /** Okunabilir test verisi olusturmak icin Builder deseni. */
    public static final class Builder {
        private final Post post = new Post();

        public Builder id(Integer id) {
            post.setId(id);
            return this;
        }

        public Builder userId(Integer userId) {
            post.setUserId(userId);
            return this;
        }

        public Builder title(String title) {
            post.setTitle(title);
            return this;
        }

        public Builder body(String body) {
            post.setBody(body);
            return this;
        }

        public Post build() {
            return post;
        }
    }
}

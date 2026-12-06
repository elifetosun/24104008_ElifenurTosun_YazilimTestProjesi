package com.yazilimtest.api.data;

import com.yazilimtest.api.models.Post;

import java.util.UUID;

/**
 * Test verisi ureten fabrika sinifi (Test Data Factory).
 * <p>
 * Test verisini test kodundan ayirmak; testlerin okunabilirligini arttirir ve
 * ayni veriyi farkli testlerde tekrar kullanmayi saglar. Benzersiz (UUID) baslik
 * kullanmak, testlerin birbirinden bagimsiz olmasina yardim eder.
 */
public final class PostDataFactory {

    private PostDataFactory() {
    }

    /** Gecerli, benzersiz basliga sahip yeni bir gonderi. */
    public static Post validNewPost() {
        return Post.builder()
                .userId(1)
                .title("Rest Assured ile API Testi - " + shortId())
                .body("Bu gonderi otomatik regresyon testi tarafindan olusturuldu.")
                .build();
    }

    /** Belirli bir kullaniciya ait yeni gonderi. */
    public static Post newPostForUser(int userId, String title, String body) {
        return Post.builder()
                .userId(userId)
                .title(title)
                .body(body)
                .build();
    }

    /** PUT ile tamamen guncellenmis gonderi (id dahil tum alanlar). */
    public static Post updatedPost(int id) {
        return Post.builder()
                .id(id)
                .userId(1)
                .title("Guncellenmis Baslik - " + shortId())
                .body("PUT istegi ile kaynagin tamami guncellendi.")
                .build();
    }

    private static String shortId() {
        return UUID.randomUUID().toString().substring(0, 8);
    }
}

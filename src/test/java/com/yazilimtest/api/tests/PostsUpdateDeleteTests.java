package com.yazilimtest.api.tests;

import com.yazilimtest.api.constants.Endpoints;
import com.yazilimtest.api.constants.TestTags;
import com.yazilimtest.api.data.PostDataFactory;
import com.yazilimtest.api.models.Post;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.concurrent.TimeUnit;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * PUT, PATCH ve DELETE istekleri ile CRUD akisinin geri kalani test edilir.
 */
@DisplayName("PUT / PATCH / DELETE - Gonderi Guncelleme ve Silme Testleri")
class PostsUpdateDeleteTests extends BaseApiTest {

    @Test
    @Tag(TestTags.REGRESSION)
    @DisplayName("PUT ile gonderinin tamami guncellenir: status 200 ve yeni degerler doner")
    void updatePost_withPut_shouldReplaceResource() {
        Post updated = PostDataFactory.updatedPost(1);

        given()
                .spec(requestSpec)
                .pathParam("id", 1)
                .body(updated)
        .when()
                .put(Endpoints.POST_BY_ID)
        .then()
                .spec(successJson)
                .statusCode(200)
                .body("id", equalTo(1))
                .body("title", equalTo(updated.getTitle()))
                .body("body", equalTo(updated.getBody()))
                .time(lessThan(MAX_RESPONSE_TIME_MS), TimeUnit.MILLISECONDS);
    }

    @Test
    @Tag(TestTags.REGRESSION)
    @DisplayName("PATCH ile sadece baslik guncellenir, diger alanlar korunur")
    void partialUpdatePost_withPatch_shouldUpdateOnlyGivenField() {
        given()
                .spec(requestSpec)
                .pathParam("id", 1)
                .body(Map.of("title", "Sadece baslik PATCH ile degisti"))
        .when()
                .patch(Endpoints.POST_BY_ID)
        .then()
                .spec(successJson)
                .statusCode(200)
                .body("id", equalTo(1))
                .body("title", equalTo("Sadece baslik PATCH ile degisti"))
                // Gonderilmeyen alanlar degismemeli
                .body("userId", equalTo(1))
                .body("body", startsWith("quia et suscipit"));
    }

    @Test
    @Tag(TestTags.REGRESSION)
    @DisplayName("DELETE ile gonderi silinir: status 200 ve bos govde doner")
    void deletePost_shouldReturn200WithEmptyBody() {
        given()
                .spec(requestSpec)
                .pathParam("id", 1)
        .when()
                .delete(Endpoints.POST_BY_ID)
        .then()
                .statusCode(200)
                .body("isEmpty()", is(true))
                .time(lessThan(MAX_RESPONSE_TIME_MS), TimeUnit.MILLISECONDS);
    }
}

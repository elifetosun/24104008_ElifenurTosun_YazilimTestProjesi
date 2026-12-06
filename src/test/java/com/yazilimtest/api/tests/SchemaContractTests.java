package com.yazilimtest.api.tests;

import com.yazilimtest.api.constants.Endpoints;
import com.yazilimtest.api.constants.TestTags;
import com.yazilimtest.api.data.PostDataFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

/**
 * Sozlesme (Contract) testleri: cevabin YAPISI JSON Schema ile dogrulanir.
 * Alan adlari, veri tipleri ve zorunlu alanlar degisirse test kirilir;
 * boylece servisi kullanan istemcileri bozacak degisiklikler erken yakalanir.
 */
@DisplayName("Sozlesme Testleri - JSON Schema Dogrulamasi")
@Tag(TestTags.CONTRACT)
@Tag(TestTags.REGRESSION)
class SchemaContractTests extends BaseApiTest {

    @Test
    @DisplayName("Tek gonderi cevabi post-schema.json semasina uyar")
    void singlePost_shouldMatchSchema() {
        given()
                .spec(requestSpec)
                .pathParam("id", 1)
        .when()
                .get(Endpoints.POST_BY_ID)
        .then()
                .spec(successJson)
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/post-schema.json"));
    }

    @Test
    @DisplayName("Gonderi listesi posts-list-schema.json semasina uyar")
    void postList_shouldMatchSchema() {
        given()
                .spec(requestSpec)
        .when()
                .get(Endpoints.POSTS)
        .then()
                .spec(successJson)
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/posts-list-schema.json"));
    }

    @Test
    @DisplayName("POST cevabi da ayni gonderi semasina uyar")
    void createdPost_shouldMatchSchema() {
        given()
                .spec(requestSpec)
                .body(PostDataFactory.validNewPost())
        .when()
                .post(Endpoints.POSTS)
        .then()
                .spec(successJson)
                .statusCode(201)
                .body(matchesJsonSchemaInClasspath("schemas/post-schema.json"));
    }

    @Test
    @DisplayName("Kullanici cevabi user-schema.json semasina uyar")
    void user_shouldMatchSchema() {
        given()
                .spec(requestSpec)
                .pathParam("id", 1)
        .when()
                .get(Endpoints.USER_BY_ID)
        .then()
                .spec(successJson)
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/user-schema.json"));
    }
}

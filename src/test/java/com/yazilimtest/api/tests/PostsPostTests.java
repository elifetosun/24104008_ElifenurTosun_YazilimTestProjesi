package com.yazilimtest.api.tests;

import com.yazilimtest.api.constants.Endpoints;
import com.yazilimtest.api.constants.TestTags;
import com.yazilimtest.api.data.PostDataFactory;
import com.yazilimtest.api.models.Post;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * POST istekleri (request body iceren) icin regresyon testleri.
 * <p>
 * Request body uc farkli yontemle gonderilir:
 * <ul>
 *   <li>Java nesnesi (POJO) -> Jackson ile otomatik JSON</li>
 *   <li>Harici JSON dosyasi (src/test/resources/testdata)</li>
 *   <li>Map yapisi</li>
 * </ul>
 */
@DisplayName("POST /posts - Gonderi Olusturma Testleri")
class PostsPostTests extends BaseApiTest {

    @Test
    @Tag(TestTags.SMOKE)
    @Tag(TestTags.REGRESSION)
    @DisplayName("POJO body ile yeni gonderi olusturulur: status 201, gonderilen veriler geri doner, hizli cevap")
    void createPost_withPojoBody_shouldReturn201() {
        // Arrange (Given): test verisi hazirlanir
        Post newPost = PostDataFactory.validNewPost();

        given()
                .spec(requestSpec)
                .body(newPost)                       // <-- REQUEST BODY (JSON)
        .when()
                .post(Endpoints.POSTS)
        .then()
                // 1) Status code kontrolu
                .statusCode(201)
                // 2) Response body icinde beklenen degerler
                .body("id", notNullValue())
                .body("id", equalTo(101))
                .body("userId", equalTo(newPost.getUserId()))
                .body("title", equalTo(newPost.getTitle()))
                .body("body", equalTo(newPost.getBody()))
                // 3) X ms altinda cevap kontrolu
                .time(lessThan(MAX_RESPONSE_TIME_MS), TimeUnit.MILLISECONDS);
    }

    @Test
    @Tag(TestTags.REGRESSION)
    @DisplayName("Harici JSON dosyasindan okunan body ile gonderi olusturulur")
    void createPost_withJsonFileBody_shouldReturn201() {
        InputStream jsonBody = getClass().getClassLoader()
                .getResourceAsStream("testdata/new-post.json");
        assertNotNull(jsonBody, "testdata/new-post.json bulunamadi");

        given()
                .spec(requestSpec)
                .body(jsonBody)
        .when()
                .post(Endpoints.POSTS)
        .then()
                .spec(successJson)
                .statusCode(201)
                .body("id", equalTo(101))
                .body("userId", equalTo(5))
                .body("title", equalTo("Yapay Zeka Destekli Yazilim Testi"))
                .body("body", containsString("Rest Assured"));
    }

    @Test
    @Tag(TestTags.REGRESSION)
    @DisplayName("Map body ile gonderi olusturulur ve cevap POJO'ya cevrilerek dogrulanir")
    void createPost_withMapBody_andDeserializeResponse() {
        Map<String, Object> body = Map.of(
                "userId", 3,
                "title", "Map ile olusturulan gonderi",
                "body", "Request body bir Map nesnesinden uretildi"
        );

        Response response =
                given()
                        .spec(requestSpec)
                        .body(body)
                .when()
                        .post(Endpoints.POSTS)
                .then()
                        .spec(successJson)
                        .statusCode(201)
                        .extract().response();

        Post created = response.as(Post.class);

        assertAll("Olusturulan gonderi alanlari",
                () -> assertEquals(101, created.getId()),
                () -> assertEquals(3, created.getUserId()),
                () -> assertEquals("Map ile olusturulan gonderi", created.getTitle()),
                () -> assertTrue(response.getTime() < MAX_RESPONSE_TIME_MS,
                        "Cevap suresi esigi asti: " + response.getTime() + " ms")
        );
    }

    @Test
    @Tag(TestTags.REGRESSION)
    @DisplayName("Cevap header'lari dogrulanir: Content-Type JSON ve UTF-8")
    void createPost_shouldReturnJsonHeaders() {
        given()
                .spec(requestSpec)
                .body(PostDataFactory.validNewPost())
        .when()
                .post(Endpoints.POSTS)
        .then()
                .statusCode(201)
                .header("Content-Type", containsString("application/json"))
                .header("Content-Type", containsStringIgnoringCase("charset=utf-8"));
    }

    static Stream<Arguments> postsToCreate() {
        return Stream.of(
                Arguments.of("Kisa veri", PostDataFactory.newPostForUser(1, "Kisa", "a")),
                Arguments.of("Turkce karakterli veri", PostDataFactory.newPostForUser(7, "Turkce karakterler: çğıöşü ÇĞİÖŞÜ", "Unicode destegi")),
                Arguments.of("Uzun veri", PostDataFactory.newPostForUser(10, "Uzun baslik ".repeat(20).trim(), "Uzun icerik ".repeat(50).trim()))
        );
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("postsToCreate")
    @Tag(TestTags.REGRESSION)
    @DisplayName("Parametrik POST: farkli veri setleri (kisa, Turkce karakter, uzun) dogru kaydedilir")
    void createPost_parameterized(String scenario, Post post) {
        given()
                .spec(requestSpec)
                .body(post)
        .when()
                .post(Endpoints.POSTS)
        .then()
                .spec(successJson)
                .statusCode(201)
                .body("userId", equalTo(post.getUserId()))
                .body("title", equalTo(post.getTitle()))
                .body("body", equalTo(post.getBody()));
    }
}

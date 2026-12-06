package com.yazilimtest.api.tests;

import com.yazilimtest.api.constants.Endpoints;
import com.yazilimtest.api.constants.TestTags;
import com.yazilimtest.api.models.Post;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.concurrent.TimeUnit;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * GET istekleri icin regresyon testleri.
 * <p>
 * Her testte odevde istenen 3 temel kontrol yapilir:
 * <ol>
 *   <li>Status code kontrolu</li>
 *   <li>Response body icerisinde beklenen deger kontrolu</li>
 *   <li>Cevabin X ms altinda donmesi kontrolu</li>
 * </ol>
 * Testler AAA / Given-When-Then yapisina gore yazilmistir.
 */
@DisplayName("GET /posts - Gonderi Okuma Testleri")
class PostsGetTests extends BaseApiTest {

    @Test
    @Tag(TestTags.SMOKE)
    @Tag(TestTags.REGRESSION)
    @DisplayName("ID=1 olan gonderi getirilir: status 200, dogru icerik, hizli cevap")
    void getPostById_shouldReturnCorrectPost() {
        given()
                .spec(requestSpec)
                .pathParam("id", 1)
        .when()
                .get(Endpoints.POST_BY_ID)
        .then()
                // 1) Status code kontrolu
                .statusCode(200)
                // 2) Response body icerisindeki beklenen degerler
                .body("id", equalTo(1))
                .body("userId", equalTo(1))
                .body("title", equalTo("sunt aut facere repellat provident occaecati excepturi optio reprehenderit"))
                .body("body", startsWith("quia et suscipit"))
                // 3) X ms altinda cevap kontrolu
                .time(lessThan(MAX_RESPONSE_TIME_MS), TimeUnit.MILLISECONDS);
    }

    @Test
    @Tag(TestTags.SMOKE)
    @Tag(TestTags.REGRESSION)
    @DisplayName("Tum gonderiler listelenir: 100 kayit doner ve her kayitta zorunlu alanlar vardir")
    void getAllPosts_shouldReturn100Posts() {
        given()
                .spec(requestSpec)
        .when()
                .get(Endpoints.POSTS)
        .then()
                .spec(successJson)
                .statusCode(200)
                .body("$", hasSize(100))
                .body("id", everyItem(notNullValue()))
                .body("title", everyItem(not(emptyString())))
                .body("[0].id", equalTo(1))
                .body("[99].id", equalTo(100))
                .time(lessThan(MAX_RESPONSE_TIME_MS), TimeUnit.MILLISECONDS);
    }

    @Test
    @Tag(TestTags.REGRESSION)
    @DisplayName("Query parametresi ile filtreleme: userId=1 icin sadece o kullanicinin 10 gonderisi doner")
    void getPostsByUserId_shouldReturnOnlyThatUsersPosts() {
        given()
                .spec(requestSpec)
                .queryParam("userId", 1)
        .when()
                .get(Endpoints.POSTS)
        .then()
                .spec(successJson)
                .statusCode(200)
                .body("$", hasSize(10))
                .body("userId", everyItem(equalTo(1)))
                .time(lessThan(MAX_RESPONSE_TIME_MS), TimeUnit.MILLISECONDS);
    }

    @ParameterizedTest(name = "[{index}] Gonderi id={0} basariyla getirilir")
    @ValueSource(ints = {1, 25, 50, 75, 100})
    @Tag(TestTags.REGRESSION)
    @DisplayName("Parametrik test: farkli ID'ler icin gonderi getirilir")
    void getPostById_parameterized(int postId) {
        given()
                .spec(requestSpec)
                .pathParam("id", postId)
        .when()
                .get(Endpoints.POST_BY_ID)
        .then()
                .spec(successJson)
                .statusCode(200)
                .body("id", equalTo(postId))
                .body("userId", allOf(greaterThanOrEqualTo(1), lessThanOrEqualTo(10)))
                .body("title", not(emptyOrNullString()));
    }

    @ParameterizedTest(name = "[{index}] Gonderi id={0} -> userId={1}")
    @CsvSource({
            "1,   1",
            "11,  2",
            "21,  3",
            "55,  6",
            "100, 10"
    })
    @Tag(TestTags.REGRESSION)
    @DisplayName("Veri odakli test (CSV): gonderi ile sahibi kullanici eslesmesi dogrulanir")
    void postShouldBelongToExpectedUser(int postId, int expectedUserId) {
        given()
                .spec(requestSpec)
                .pathParam("id", postId)
        .when()
                .get(Endpoints.POST_BY_ID)
        .then()
                .spec(successJson)
                .statusCode(200)
                .body("userId", equalTo(expectedUserId));
    }

    @Test
    @Tag(TestTags.REGRESSION)
    @DisplayName("Ic ice kaynak: 1 numarali gonderinin 5 yorumu vardir ve hepsi bu gonderiye aittir")
    void getCommentsOfPost_shouldReturnCommentsOfThatPost() {
        given()
                .spec(requestSpec)
                .pathParam("id", 1)
        .when()
                .get(Endpoints.POST_COMMENTS)
        .then()
                .spec(successJson)
                .statusCode(200)
                .body("$", hasSize(5))
                .body("postId", everyItem(equalTo(1)))
                .body("email", everyItem(containsString("@")))
                .time(lessThan(MAX_RESPONSE_TIME_MS), TimeUnit.MILLISECONDS);
    }

    @Test
    @Tag(TestTags.REGRESSION)
    @DisplayName("Deserialization: cevap Java nesnesine (POJO) cevrilip JUnit assertion'lari ile dogrulanir")
    void getPosts_deserializeToPojoList() {
        List<Post> posts =
                given()
                        .spec(requestSpec)
                        .queryParam("userId", 2)
                .when()
                        .get(Endpoints.POSTS)
                .then()
                        .spec(successJson)
                        .statusCode(200)
                        .extract()
                        .jsonPath()
                        .getList("$", Post.class);

        assertFalse(posts.isEmpty(), "Gonderi listesi bos olmamali");
        assertAll("Tum gonderiler userId=2'ye ait olmali ve alanlari dolu olmali",
                posts.stream().map(p -> () -> {
                    assertEquals(2, p.getUserId(), "Yanlis userId: " + p);
                    assertFalse(p.getTitle().isBlank(), "Baslik bos: " + p);
                }));
    }
}

package com.yazilimtest.api.tests;

import com.yazilimtest.api.constants.Endpoints;
import com.yazilimtest.api.constants.TestTags;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.concurrent.TimeUnit;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Negatif senaryolar: servis hatali isteklerde de dogru davranmali.
 * Iyi bir regresyon seti sadece "mutlu yolu" (happy path) degil, hata yollarini da kapsar.
 */
@DisplayName("Negatif Senaryolar - Hatali Istekler")
@Tag(TestTags.NEGATIVE)
@Tag(TestTags.REGRESSION)
class NegativeTests extends BaseApiTest {

    @ParameterizedTest(name = "[{index}] Var olmayan gonderi id={0} -> 404")
    @ValueSource(ints = {0, 101, 9999, -1})
    @DisplayName("Var olmayan gonderi istendiginde 404 Not Found ve bos govde doner")
    void getNonExistingPost_shouldReturn404(int invalidId) {
        given()
                .spec(requestSpec)
                .pathParam("id", invalidId)
        .when()
                .get(Endpoints.POST_BY_ID)
        .then()
                .statusCode(404)
                .body("isEmpty()", is(true))
                .time(lessThan(MAX_RESPONSE_TIME_MS), TimeUnit.MILLISECONDS);
    }

    @Test
    @DisplayName("Tanimsiz endpoint istendiginde 404 doner")
    void getUnknownEndpoint_shouldReturn404() {
        given()
                .spec(requestSpec)
        .when()
                .get("/bu-endpoint-yok")
        .then()
                .statusCode(404);
    }

    @Test
    @DisplayName("Var olmayan kullanici istendiginde 404 doner")
    void getNonExistingUser_shouldReturn404() {
        given()
                .spec(requestSpec)
                .pathParam("id", 999)
        .when()
                .get(Endpoints.USER_BY_ID)
        .then()
                .statusCode(404);
    }

    @Test
    @DisplayName("Filtreye uyan kayit yoksa bos liste doner (200 + [])")
    void filterWithNoMatch_shouldReturnEmptyList() {
        given()
                .spec(requestSpec)
                .queryParam("userId", 12345)
        .when()
                .get(Endpoints.POSTS)
        .then()
                .statusCode(200)
                .body("$", empty());
    }
}

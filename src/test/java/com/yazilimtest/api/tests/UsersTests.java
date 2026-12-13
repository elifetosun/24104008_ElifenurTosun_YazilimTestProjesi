package com.yazilimtest.api.tests;

import com.yazilimtest.api.constants.Endpoints;
import com.yazilimtest.api.constants.TestTags;
import com.yazilimtest.api.models.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.concurrent.TimeUnit;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * /users kaynagi: ic ice (nested) JSON alanlarinin dogrulanmasi.
 */
@DisplayName("GET /users - Kullanici Testleri")
class UsersTests extends BaseApiTest {

    @Test
    @Tag(TestTags.SMOKE)
    @Tag(TestTags.REGRESSION)
    @DisplayName("10 kullanici listelenir ve tum e-posta adresleri gecerli formattadir")
    void getAllUsers_shouldReturnTenUsersWithValidEmails() {
        given()
                .spec(requestSpec)
        .when()
                .get(Endpoints.USERS)
        .then()
                .spec(successJson)
                .statusCode(200)
                .body("$", hasSize(10))
                .body("email", everyItem(matchesPattern("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")))
                .body("username", hasItems("Bret", "Antonette"))
                .time(lessThan(MAX_RESPONSE_TIME_MS), TimeUnit.MILLISECONDS);
    }

    @Test
    @Tag(TestTags.REGRESSION)
    @DisplayName("ID=1 kullanicisinin ic ice adres ve sirket bilgileri dogrulanir (JsonPath)")
    void getUserById_shouldReturnNestedFields() {
        given()
                .spec(requestSpec)
                .pathParam("id", 1)
        .when()
                .get(Endpoints.USER_BY_ID)
        .then()
                .spec(successJson)
                .statusCode(200)
                .body("name", equalTo("Leanne Graham"))
                .body("username", equalTo("Bret"))
                .body("email", equalTo("Sincere@april.biz"))
                .body("address.city", equalTo("Gwenborough"))
                .body("address.zipcode", equalTo("92998-3874"))
                .body("address.geo.lat", equalTo("-37.3159"))
                .body("company.name", equalTo("Romaguera-Crona"));
    }

    @Test
    @Tag(TestTags.REGRESSION)
    @DisplayName("Kullanici cevabi POJO'ya cevrilir ve nesne uzerinden dogrulanir")
    void getUserById_deserializeToPojo() {
        User user =
                given()
                        .spec(requestSpec)
                        .pathParam("id", 2)
                .when()
                        .get(Endpoints.USER_BY_ID)
                .then()
                        .spec(successJson)
                        .statusCode(200)
                        .extract().as(User.class);

        assertAll("Kullanici 2",
                () -> assertEquals(2, user.getId()),
                () -> assertEquals("Ervin Howell", user.getName()),
                () -> assertEquals("Antonette", user.getUsername()),
                () -> assertNotNull(user.getAddress(), "Adres bos olmamali"),
                () -> assertEquals("Wisokyburgh", user.getAddress().getCity()),
                () -> assertEquals("Deckow-Crist", user.getCompany().getName())
        );
    }

    @Test
    @Tag(TestTags.REGRESSION)
    @DisplayName("Groovy GPath sorgusu: Gwenborough sehrinde yasayan kullanicinin adi bulunur")
    void findUserByCity_withGPath() {
        given()
                .spec(requestSpec)
        .when()
                .get(Endpoints.USERS)
        .then()
                .statusCode(200)
                .body("find { it.address.city == 'Gwenborough' }.name", equalTo("Leanne Graham"))
                .body("findAll { it.id > 8 }.username", contains("Delphine", "Moriah.Stanton"));
    }
}

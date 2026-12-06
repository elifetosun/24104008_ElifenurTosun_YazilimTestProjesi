package com.yazilimtest.api.specs;

import com.yazilimtest.api.config.TestConfig;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

import java.util.concurrent.TimeUnit;

import static org.hamcrest.Matchers.lessThan;

/**
 * Tum testlerde ortak kullanilan istek (request) ve cevap (response) sablonlari.
 * <p>
 * Base URL, header'lar, content-type, loglama ve ortak dogrulamalar (sure, content-type)
 * tek yerde tanimlanir. Testler sadece kendine ozgu kismi yazar (DRY prensibi).
 */
public final class Specs {

    private Specs() {
    }

    /** JSON istekleri icin ortak request spesifikasyonu. */
    public static RequestSpecification requestSpec() {
        RequestSpecBuilder builder = new RequestSpecBuilder()
                .setBaseUri(TestConfig.baseUrl())
                .setContentType(ContentType.JSON)
                .addHeader("User-Agent", "RestAssured-Regression-Tests/1.0");

        if (TestConfig.logAll()) {
            builder.addFilter(new RequestLoggingFilter(LogDetail.ALL))
                   .addFilter(new ResponseLoggingFilter(LogDetail.ALL));
        }
        return builder.build();
    }

    /**
     * Basarili JSON cevaplari icin ortak dogrulamalar:
     * content-type JSON olmali ve cevap konfigurasyondaki sureden kisa surede donmeli.
     */
    public static ResponseSpecification successJsonResponse() {
        return new ResponseSpecBuilder()
                .expectContentType(ContentType.JSON)
                .expectResponseTime(lessThan(TestConfig.maxResponseTimeMs()), TimeUnit.MILLISECONDS)
                .build();
    }
}

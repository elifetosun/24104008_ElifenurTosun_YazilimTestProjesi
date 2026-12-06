package com.yazilimtest.api.tests;

import com.yazilimtest.api.config.TestConfig;
import com.yazilimtest.api.specs.Specs;
import io.restassured.RestAssured;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import org.junit.jupiter.api.BeforeAll;

import java.util.Locale;

/**
 * Tum test siniflarinin miras aldigi temel sinif.
 * Ortak kurulum (setup) burada bir kez yapilir.
 */
public abstract class BaseApiTest {

    /** "x sure altinda cevap" kontrolu icin esik (ms). */
    protected static long MAX_RESPONSE_TIME_MS;

    protected static RequestSpecification requestSpec;
    protected static ResponseSpecification successJson;

    @BeforeAll
    static void globalSetup() {
        // "Turkish I" problemine karsi koruma: IDE'den (IntelliJ vb.) kosulsa bile
        // Turkce locale'de Groovy "FAILURE" -> "faılure" donusumu yapip 4xx cevaplarini
        // isleyemez. Locale Ingilizce'ye sabitlenir. (Maven'da pom.xml argLine ile de ayarli.)
        Locale.setDefault(Locale.US);

        MAX_RESPONSE_TIME_MS = TestConfig.maxResponseTimeMs();
        requestSpec = Specs.requestSpec();
        successJson = Specs.successJsonResponse();

        // Bir test basarisiz olursa istek ve cevabin tamami otomatik loglanir
        // -> hata ayiklama (debug) kolaylasir.
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }
}

package com.yazilimtest.api.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Test konfigurasyonunu tek bir yerden yoneten sinif.
 * <p>
 * Degerler once {@code src/test/resources/config.properties} dosyasindan okunur.
 * Ayni anahtar komut satirindan verilirse (ornek: {@code mvn test -Dmax.response.time.ms=1500})
 * sistem ozelligi dosyadaki degeri ezer. Boylece kod degistirmeden farkli ortamlarda
 * (local, CI, test, staging) testler kosulabilir.
 */
public final class TestConfig {

    private static final String CONFIG_FILE = "config.properties";
    private static final Properties PROPERTIES = load();

    private TestConfig() {
        // Yardimci sinif: nesnesi olusturulmaz
    }

    private static Properties load() {
        Properties props = new Properties();
        try (InputStream in = TestConfig.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (in == null) {
                throw new IllegalStateException(CONFIG_FILE + " classpath'te bulunamadi");
            }
            props.load(in);
        } catch (IOException e) {
            throw new IllegalStateException(CONFIG_FILE + " okunamadi", e);
        }
        return props;
    }

    private static String get(String key) {
        String value = System.getProperty(key, PROPERTIES.getProperty(key));
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Konfigurasyon anahtari tanimli degil: " + key);
        }
        return value.trim();
    }

    /** Test edilen servisin temel adresi. */
    public static String baseUrl() {
        return get("base.url");
    }

    /** Her istegin donmesi gereken maksimum sure (milisaniye). */
    public static long maxResponseTimeMs() {
        return Long.parseLong(get("max.response.time.ms"));
    }

    /** true ise tum istek/cevaplar konsola loglanir; false ise sadece hata durumunda. */
    public static boolean logAll() {
        return Boolean.parseBoolean(get("log.all"));
    }
}

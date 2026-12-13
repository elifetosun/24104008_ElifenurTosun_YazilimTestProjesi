package com.yazilimtest.api.constants;

/**
 * JUnit 5 @Tag degerleri.
 * <ul>
 *   <li><b>smoke</b>: En kritik, hizli kosan temel testler (her commit'te).</li>
 *   <li><b>regression</b>: Tum davranisi kapsayan regresyon seti (gece / release oncesi).</li>
 *   <li><b>negative</b>: Hatali istek senaryolari.</li>
 *   <li><b>contract</b>: JSON Schema ile sozlesme dogrulamasi.</li>
 * </ul>
 * Ornek: {@code mvn test -Dgroups=smoke}
 */
public final class TestTags {

    private TestTags() {
    }

    public static final String SMOKE = "smoke";
    public static final String REGRESSION = "regression";
    public static final String NEGATIVE = "negative";
    public static final String CONTRACT = "contract";
}

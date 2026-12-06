# Rest Assured ile Otomatik API Regresyon Testi

> **Ders:** Yazılım Test Mühendisliği — Proje Ödevi  
> **Öğrenci:** Elifenur Tosun — `24104008`  
> **Test Edilen Servis:** [JSONPlaceholder](https://jsonplaceholder.typicode.com) *(ücretsiz, online örnek REST API)*

![Java](https://img.shields.io/badge/Java-17%2B-orange?logo=openjdk)
![Maven](https://img.shields.io/badge/Maven-3.9-C71A36?logo=apachemaven)
![JUnit 5](https://img.shields.io/badge/JUnit-5.11-25A162?logo=junit5)
![Rest Assured](https://img.shields.io/badge/Rest%20Assured-5.5-0F766E)
![Tests](https://img.shields.io/badge/Tests-40%20passed-22C55E)

---

## Sunum Dosyası

Proje kapsamında hazırlanan **"Yapay Zeka Destekli Yazılım Test Mühendisliği"** sunumu bu depoda yer almaktadır:

- [`sunum/Yazilim_Test_Muhendisligi_Sunum.pptx`](sunum/Yazilim_Test_Muhendisligi_Sunum.pptx) *(15 slayt + her slayt için konuşmacı notları)*
- [`sunum/Yazilim_Test_Muhendisligi_Sunum.pdf`](sunum/Yazilim_Test_Muhendisligi_Sunum.pdf) *(Tarayıcıda doğrudan görüntüleme için PDF)*

---

## Ödev Gereksinimleri Karşılama Tablosu

| Gereksinim | Uygulama |
|---|---|
| Rest Assured + Java + Maven + JUnit | Rest Assured `5.5.0`, Java `17`, Maven Wrapper (`mvnw`), JUnit `5.11.3` |
| Status code kontrolü | `.statusCode(200 / 201 / 404)` |
| Response body değer kontrolü | JsonPath/GPath + Hamcrest (`equalTo`, `hasSize`, `everyItem`), POJO deserialization, JSON Schema |
| X süre altında cevap kontrolü | `.time(lessThan(MAX_RESPONSE_TIME_MS), TimeUnit.MILLISECONDS)` *(varsayılan: 3000 ms, `-D` ile değiştirilebilir)* |
| GET ve POST örnekleri | `PostsGetTests` (15 test), `PostsPostTests` (7 test) + `PUT / PATCH / DELETE`, `Users`, `Negative`, `Schema` |
| Request body (JSON) | 3 farklı yöntem: **POJO** (Jackson), **harici JSON dosyası** (`testdata/new-post.json`), **Map** |
| İyi kodlama ve test pratikleri | DRY (`Specs`), dışsallaştırılmış konfig (`config.properties`), Builder & Data Factory, `@Tag`, parametrik testler, sözleşme testleri, CI/CD |

---

## Proje Yapısı

```text
rest-assured-api-test/
├── .github/workflows/
│   └── api-tests.yml                  # GitHub Actions CI (push, PR, her gece 03:00, elle tetikleme)
├── sunum/
│   └── Yazilim_Test_Muhendisligi_Sunum.pptx
├── pom.xml                            # Bağımlılıklar ve Surefire yapılandırması
├── mvnw / mvnw.cmd                    # Maven Wrapper (Maven kurulu olmasa da çalışır)
└── src/test/
    ├── java/com/yazilimtest/api/
    │   ├── config/
    │   │   └── TestConfig.java        # config.properties + -D sistem özelliği ile ezme
    │   ├── constants/
    │   │   ├── Endpoints.java         # Tek merkezden endpoint tanımları
    │   │   └── TestTags.java          # smoke, regression, negative, contract etiketleri
    │   ├── models/
    │   │   ├── Post.java              # /posts POJO + Builder deseni
    │   │   └── User.java              # /users POJO (iç içe Address & Company)
    │   ├── data/
    │   │   └── PostDataFactory.java   # UUID ile benzersiz test verisi üreten fabrika
    │   ├── specs/
    │   │   └── Specs.java             # Ortak RequestSpecification & ResponseSpecification
    │   └── tests/
    │       ├── BaseApiTest.java       # Ortak kurulum, hata anında loglama, locale koruması
    │       ├── PostsGetTests.java     # GET /posts (15 test: tekil, liste, filtre, @ValueSource, @CsvSource, POJO)
    │       ├── PostsPostTests.java    # POST /posts (7 test: POJO, JSON dosyası, Map, header, @MethodSource)
    │       ├── PostsUpdateDeleteTests.java  # PUT, PATCH, DELETE (3 test)
    │       ├── UsersTests.java        # GET /users (4 test: regex e-posta, iç içe JSON, GPath, POJO)
    │       ├── NegativeTests.java     # Hatalı istekler & 404 doğrulamaları (7 test)
    │       └── SchemaContractTests.java     # JSON Schema sözleşme testleri (4 test)
    └── resources/
        ├── config.properties          # base.url, max.response.time.ms, log.all
        ├── schemas/                   # post-schema.json, posts-list-schema.json, user-schema.json
        └── testdata/
            └── new-post.json          # Harici JSON request body örneği
```

---

## Kurulum ve Çalıştırma

### Gereksinimler
- **Java 17** veya üzeri (Maven kurulu olması gerekmez; projede Maven Wrapper dahildir).

### Komutlar

**Windows (PowerShell / CMD):**
```powershell
# Tüm testleri çalıştır (40 test)
.\mvnw.cmd test

# Sadece kritik Smoke testleri çalıştır
.\mvnw.cmd test -Dgroups=smoke

# Sadece Sözleşme (JSON Schema) testlerini çalıştır
.\mvnw.cmd test -Dgroups=contract

# Sadece Negatif testleri çalıştır
.\mvnw.cmd test -Dgroups=negative

# Tek bir test sınıfını tüm HTTP istek/cevap loglarıyla çalıştır
.\mvnw.cmd test -Dtest=PostsPostTests -Dlog.all=true

# Cevap süresi eşiğini komut satırından değiştir (örnek: 1500 ms)
.\mvnw.cmd test -Dmax.response.time.ms=1500
```

**macOS / Linux:**
```bash
./mvnw test
./mvnw test -Dgroups=smoke
```

---

## Test Kapsamı (Toplam 40 Test)

| Test Sınıfı | Test Sayısı | Kapsam |
|---|---:|---|
| `PostsGetTests` | 15 | Tekil GET, liste (100 kayıt), `userId` filtresi, yorumlar, `@ValueSource`, `@CsvSource`, POJO deserialization |
| `PostsPostTests` | 7 | POJO body, harici JSON dosyası body, Map body, header kontrolü, `@MethodSource` (kısa / Türkçe karakter / uzun) |
| `NegativeTests` | 7 | Olmayan post ID (`0, 101, 9999, -1` → 404), tanımsız endpoint, olmayan kullanıcı, eşleşmeyen filtre |
| `SchemaContractTests` | 4 | Tek post, post listesi, POST cevabı ve kullanıcı için JSON Schema (Draft-07) doğrulaması |
| `UsersTests` | 4 | E-posta regex doğrulaması, iç içe JSON alanları, POJO deserialization, Groovy GPath sorgusu |
| `PostsUpdateDeleteTests` | 3 | `PUT` tam güncelleme, `PATCH` kısmi güncelleme, `DELETE` silme |

---

## Geliştirme Notu: "Türkçe İ" (Locale) Koruması

Türkçe işletim sistemlerinde (`tr-TR`) `"FAILURE".toLowerCase()` ifadesi noktasız `ı` ile `"faılure"` ürettiği için Rest Assured'ın içindeki Groovy HTTP istemcisi `4xx` cevaplarını işlerken `HttpResponseException` fırlatabilmektedir. Bu projede testlerin her işletim sisteminde ve her dil ayarında sorunsuz çalışması için hem `pom.xml` (`<argLine>-Duser.language=en -Duser.country=US</argLine>`) hem de `BaseApiTest` (`Locale.setDefault(Locale.US)`) katmanında koruma eklenmiştir.

---

## Kaynaklar

- [Rest Assured](https://rest-assured.io/) — [GitHub](https://github.com/rest-assured/rest-assured)
- [JUnit 5 User Guide](https://junit.org/junit5/docs/current/user-guide/)
- [JSONPlaceholder](https://jsonplaceholder.typicode.com/)
- [JSON Schema](https://json-schema.org/)

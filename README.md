# Rest Assured API Regresyon Testleri

**Ders:** Sektörde Yazılım Test Mühendisliği — Proje Ödevi  
**Öğrenci:** Elifenur Tosun — 24104008  
**Test Edilen Servis:** [JSONPlaceholder](https://jsonplaceholder.typicode.com) *(ücretsiz, online örnek REST API)*

Bu proje, **Rest Assured** kütüphanesi ile **Java + Maven + JUnit 5** kullanılarak hazırlanmış otomatik API regresyon testi projesidir.

## Kullanılan Teknolojiler

| Araç | Sürüm | Görevi |
|---|---|---|
| Java | 17+ | Programlama dili |
| Maven | 3.9 (Wrapper dahil) | Bağımlılık yönetimi ve testleri çalıştırma |
| JUnit 5 (Jupiter) | 5.11.3 | Test çatısı, parametrik testler ve `@Tag` |
| Rest Assured | 5.5.0 | HTTP istekleri gönderme ve cevap doğrulama |
| Jackson | 2.18.1 | Java nesnesi (POJO) ↔ JSON dönüşümü |
| Hamcrest | 3.0 | Okunabilir assertion eşleştiricileri |
| JSON Schema Validator | 5.5.0 | API cevap yapısının şema doğrulaması |

## Proje Yapısı

```text
src/test/
├── java/com/yazilimtest/api/
│   ├── config/TestConfig.java                # config.properties ve -D parametre yönetimi
│   ├── constants/Endpoints.java              # API uç noktaları
│   ├── constants/TestTags.java               # smoke, regression, contract, negative etiketleri
│   ├── data/PostDataFactory.java             # Benzersiz (UUID) test verisi üretici
│   ├── models/Post.java                      # /posts POJO ve Builder
│   ├── models/User.java                      # /users POJO
│   ├── specs/Specs.java                      # Ortak Request/Response spesifikasyonları
│   └── tests/
│       ├── BaseApiTest.java                  # Ortak kurulum ve hata anında loglama
│       ├── PostsGetTests.java                # GET /posts testleri (15 test)
│       ├── PostsPostTests.java               # POST /posts testleri, JSON request body ile (7 test)
│       ├── PostsUpdateDeleteTests.java       # PUT, PATCH ve DELETE testleri (3 test)
│       ├── UsersTests.java                   # GET /users iç içe JSON testleri (4 test)
│       ├── NegativeTests.java                # 404 ve hatalı istek testleri (7 test)
│       └── SchemaContractTests.java          # JSON Schema sözleşme testleri (4 test)
└── resources/
    ├── config.properties                     # Base URL ve maksimum cevap süresi (3000 ms)
    ├── schemas/                              # JSON Schema tanımları
    └── testdata/new-post.json                # Harici JSON request body dosyası

sunum/
├── Yazilim_Test_Muhendisligi_Sunum.pptx      # PowerPoint sunumu
└── Yazilim_Test_Muhendisligi_Sunum.pdf       # PDF sunumu
```

## Test Kapsamı

Her temel testte ödevde istenen üç kontrol sağlanmaktadır:
- **Status code kontrolü** (`200`, `201`, `404`)
- **Response body değer kontrolü** (JsonPath, Hamcrest, POJO deserialization, JSON Schema)
- **Cevap süresi kontrolü** (`< 3000 ms`, komut satırından değiştirilebilir)

Projede **GET** ve **JSON request body içeren POST** (POJO, harici JSON dosyası ve Map ile) örneklerinin yanı sıra **PUT, PATCH, DELETE**, negatif senaryolar ve JSON Schema sözleşme testleriyle toplam **40 otomatik test** yer almaktadır.

## Çalıştırma

Projede Maven Wrapper (`mvnw` / `mvnw.cmd`) bulunduğu için sistemde Maven kurulu olmasa da **Java 17+** ile doğrudan çalıştırılabilir:

```powershell
# Tüm testleri çalıştır (40 test)
.\mvnw.cmd test

# Sadece smoke testleri
.\mvnw.cmd test -Dgroups=smoke

# Tek bir test sınıfını tüm HTTP loglarıyla çalıştır
.\mvnw.cmd test -Dtest=PostsPostTests -Dlog.all=true

# Cevap süresi eşiğini komut satırından değiştir
.\mvnw.cmd test -Dmax.response.time.ms=1500
```

## Sunum

- [Yazilim_Test_Muhendisligi_Sunum.pptx](sunum/Yazilim_Test_Muhendisligi_Sunum.pptx)
- [Yazilim_Test_Muhendisligi_Sunum.pdf](sunum/Yazilim_Test_Muhendisligi_Sunum.pdf)

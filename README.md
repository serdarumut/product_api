# product_api

Spring Boot ile yazdığım basit bir mağaza API'si. Ürünleri, kategorileri ve siparişleri yönetiyor. Spring Boot öğrenirken adım adım geliştirdiğim bir proje.

## Kullandıklarım

- Java 21, Spring Boot 4
- Spring Data JPA, Hibernate
- H2 (geliştirme ortamı), PostgreSQL (prod)
- Docker, Docker Compose
- Bean Validation
- Swagger (springdoc-openapi)
- Lombok
- Spring Security (JWT, BCrypt, roller)
- Apache Kafka (bildirim servisine mesaj)
- Spring Cache
- JUnit 5, Mockito

## Çalıştırma

```
./mvnw spring-boot:run
```

Uygulama 8080 portunda açılıyor. Swagger arayüzü: http://localhost:8080/swagger-ui.html

Varsayılan profil `dev`. Veritabanı olarak bellekte H2 kullanılıyor ve açılışta `data.sql` ile örnek veri yükleniyor.

Docker ile çalıştırmak için önce `.env.example` dosyasını `.env` adıyla kopyalayıp şifreleri doldurmak gerekiyor (`JWT_SECRET` en az 32 karakter olmalı), sonra:

```
docker compose up -d --build
```

Bu komut PostgreSQL'i, Kafka'yı, uygulamayı ve bildirim servisini birlikte ayağa kaldırıyor (4 container). Uygulama `prod` profiliyle çalışıyor ve PostgreSQL'e bağlanıyor. Veriler volume'da tutulduğu için container'lar silinse bile kaybolmuyor.

## Bildirim servisi

`notification-service` klasöründe ayrı küçük bir Spring Boot uygulaması var. Web tarafı yok, sadece Kafka'yı dinliyor.

Sipariş veritabanına kesin kaydedildikten sonra (`@TransactionalEventListener(AFTER_COMMIT)`) product_api, `order-created` topic'ine bir mesaj gönderiyor. Bildirim servisi bu mesajı `@KafkaListener` ile alıp işliyor (şimdilik log'a yazıyor). İki servis birbirini doğrudan çağırmıyor. Bildirim servisi kapalıysa sipariş yine oluşuyor, mesaj Kafka'da bekliyor ve servis açılınca işleniyor.

## Giriş ve roller

`POST /auth/register` ile kayıt olunuyor, yeni kullanıcı her zaman USER rolüyle oluşuyor. Açılışta bir `admin` kullanıcısı oluşturuluyor.

`POST /auth/login` kullanıcı adı ve şifreyle bir JWT dönüyor (1 saat geçerli, içinde kullanıcı adı ve rol var). Sonraki isteklerde `Authorization: Bearer <token>` başlığı gönderiliyor. Sunucu oturum tutmuyor (stateless). Swagger'da sağ üstteki Authorize butonundan token girilebiliyor.

- Ürünleri listelemek herkese açık
- Ürün ekleme, güncelleme, silme sadece ADMIN
- Sipariş için giriş gerekiyor. Kullanıcı sadece kendi siparişlerini görüp iptal edebiliyor, ADMIN hepsini görüyor.

## Endpointler

Ürünler

- `GET /products`
- `GET /products/{id}`
- `GET /products/search?name=...`
- `GET /products/page?page=0&size=10&sort=price,desc`
- `POST /products`
- `POST /products/bulk`
- `PUT /products/{id}`
- `DELETE /products/{id}`

Siparişler

- `GET /orders`
- `GET /orders/{id}`
- `POST /orders`
- `DELETE /orders/{id}` (iptal, stok geri ekleniyor)

Kullanıcı

- `POST /auth/register`
- `POST /auth/login`

## Notlar

- Sipariş verilince ürünlerin stoğu düşüyor, stok yetmezse 409 dönüyor. Siparişteki bir ürün hata verirse işlemin tamamı geri alınıyor.
- Listelemelerde N+1 problemini join fetch ve EntityGraph ile çözdüm.
- Hatalar GlobalExceptionHandler üzerinden ProblemDetail formatında dönüyor.
- Aynı anda iki siparişin stoğu yanlış düşürmemesi için üründe `@Version` (optimistic locking) var.
- Bildirim, sipariş veritabanına kesin kaydedildikten sonra gönderiliyor (`@TransactionalEventListener`).
- Siparişte kullanılan bir ürün silinmek istenirse 409 dönüyor.
- Ürün listesi cache'te tutuluyor (`@Cacheable`). Ürün eklenince, güncellenince, silinince ya da sipariş stoğu değiştirince cache temizleniyor (`@CacheEvict`).
- Şifreler ve JWT anahtarı koda yazılmıyor, prod'da ortam değişkenlerinden (`.env`) okunuyor.

## Geliştirilebilecek noktalar

Öğrenme sürecinde bazı yerleri bilerek basit tuttum. Gerçek bir projede şunları farklı yapardım:

- **Para tipi:** Fiyat ve tutarlar `double`. Ondalık hatalarını önlemek için `BigDecimal` kullanılmalı.
- **Kafka'ya gönderim:** Sipariş kaydedildiği anda Kafka kapalıysa mesaj kayboluyor. Outbox pattern ile mesaj siparişle aynı transaction'da bir tabloya yazılıp ayrıca gönderilebilir.
- **Tekrar gelen mesajlar:** Kafka aynı mesajı birden fazla teslim edebilir. Bildirim servisi işlenen sipariş id'lerini tutarak tekrarları atlamalı (idempotent consumer).
- **Sipariş iptali:** İptal edilen sipariş siliniyor. Bunun yerine `CANCELLED` gibi bir durum alanıyla kayıt saklanmalı.
- **Oturum:** Token 1 saat geçerli ve çıkış yok. Kısa ömürlü token ile refresh token kullanılabilir.
- **Veritabanı değişiklikleri:** Prod'da `ddl-auto=update` kullanılıyor. Flyway veya Liquibase ile versiyonlu migration'lar daha güvenli.
- **Cache:** Cache uygulama belleğinde. Birden fazla kopya çalışırsa Redis gibi ortak bir cache gerekir.

## Testler

```
./mvnw test
```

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
- RestClient
- JUnit 5, Mockito

## Çalıştırma

```
./mvnw spring-boot:run
```

Uygulama 8080 portunda açılıyor. Swagger arayüzü: http://localhost:8080/swagger-ui.html

Varsayılan profil `dev`. Veritabanı olarak bellekte H2 kullanılıyor ve açılışta `data.sql` ile örnek veri yükleniyor.

Docker ile çalıştırmak için:

```
docker compose up -d --build
```

Bu komut PostgreSQL'i, uygulamayı ve bildirim servisini birlikte ayağa kaldırıyor. Uygulama `prod` profiliyle çalışıyor ve PostgreSQL'e bağlanıyor. Veriler volume'da tutulduğu için container'lar silinse bile kaybolmuyor.

## Bildirim servisi

`notification-service` klasöründe ayrı küçük bir Spring Boot uygulaması var, 8081 portunda çalışıyor. Sipariş oluşunca product_api RestClient ile bu servise `POST /notifications` isteği atıyor. Bildirim servisi kapalıysa ya da geç cevap verirse sipariş yine kaydediliyor, hata sadece log'a yazılıyor (timeout 3 saniye).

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

## Notlar

- Sipariş verilince ürünlerin stoğu düşüyor, stok yetmezse 409 dönüyor. Siparişteki bir ürün hata verirse işlemin tamamı geri alınıyor.
- Listelemelerde N+1 problemini join fetch ve EntityGraph ile çözdüm.
- Hatalar GlobalExceptionHandler üzerinden ProblemDetail formatında dönüyor.

## Testler

```
./mvnw test
```

Repository veritabanına erişen katman kısmımızdır. Hepsi interface, gövdelerini biz yzmıyoruz. Spring Data çalışırken kendisi üretiyor. JpaRepo'yu extend ediyoruz hazır metotlar geliyor.

Dikkat :

1. findByNameContainingIgnoreCase'in gövdesi nerede? → Yok. Spring Data metodun adından sorguyu üretiyor.
2. join fetch ile @EntityGraph farkı?" → İkisi de ilişkiyi aynı sorguda getiriyor. Biri JPQL'in içinde, diğeri etiketle.
3. left join yerine join yazsan? → ilişkisi boş olan kayıtlar (kategorisiz ürün, satırsız sipariş) listeden düşer.
4. data-prod.sql'deki WHERE NOT EXISTS'i silsen? → her açılışta ürünler tekrar eklenir.

JPQL = Jakarta Persistence Query Language yani jpa'nın kendi sorgu dili. SQL'e çok benser farkı ise : 
SQL -> Tablolar, sütunlar üstünde çalışır
JPQL -> Entitiy sınıfları ve alanları üzerinde çalışır.


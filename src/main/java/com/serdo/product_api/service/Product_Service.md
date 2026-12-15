Burası bizim uygulamamızın beyni, iş kurallarının toplandığı yerdir. Controller isteği alıp service'e verdikten sonra buradaki service kuralları uygulanır. Repository üzerindenveri tabanıyla konuşur ve sonucu DTO'ya çevirip geri verir. Böylece entitiyler dışarıya sızmaz ve kurallar da tek yerde durur. 

Dikkat Bölgesi : 

1. update'te neden save yok? → dirty checking, transaction içinde gelen entity değişince Hibernate kendisi UPDATE yapıyor
2. delete'teki findProduct satırını silsen → olmayan id için 404 yerine 204 döner
3. existsItemWithProduct kontrolünü silsen? → siparişteki ürünü silmek foreign key hatası verir, 500
4. createAll'daki @Transactional'ı silsen? → sınıftaki readOnly geçerli olur, hiçbir ürün kaydedilmez
5. POST neden ResponseEntity? → düz nesne 200 verir, yeni kayıtta 201 doğru
6. Controller neden repository kullanmıyor?" → iş kuralları service'te, atlanırsa kontroller devre dışı kalır


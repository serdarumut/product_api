DTO = Data Transfer Object, dışarı ile konuştuğumuz kısım.
Entitiy'leri doğrudan alsaydık kullanıcı dokunmaması gereken alanları (id role version) doldurabilirdi. Buna mass assignment diyoruz.
Entitiy'leri doğrudan dönseydik büyün alanlar json'a gider (password hashi de dahil) LAZY ilişkilerimiz hata verir ya da sonsuz döngüye girerdi.

Request kısmında içine ne girebilir (validation kuralları)
Response kısmında dışarı ne çıkar (entitiyden çevrilen from metodu)

Hepsi record şeklinde kısa değiştirilemez sadece veri taşıyor. Getter yerine request.name gibi okunuyor.


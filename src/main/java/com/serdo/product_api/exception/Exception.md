Bir sorun gördüğümüzde hata fırlatmamız, işi orada kesmemiz ve bunu loglara kaydetmemiz gerekiyor. 
Exception yukarı doğru çıkıyor:  service → controller → GlobalExceptionHandler. Hata masası exception'ın tipine bakıp doğru durum kodunu ve düzgün bir JSON cevabı hazırlıyor.

`Hangisi hangi kodu dönüyor:

  2xx → işlem başarılı
  - 200: istediğin veri burada (GET, PUT)
  - 201: yeni kayıt oluşturuldu (POST)
  - 204: silindi, dönecek bir şey yok (DELETE)

  4xx → istemci hata yaptı
  - 400: istek bozuk (boş isim, eksi fiyat, hatalı JSON)
  - 401: kim olduğunu bilmiyorum (giriş yok ya da şifre yanlış)
  - 403: kim olduğunu biliyorum ama iznin yok (USER ürün silmeye çalışıyor)
  - 404: aradığın yok (olmayan ürün ya da sipariş)
  - 409: istek düzgün ama durumla çakışıyor (stok yetmiyor, kullanıcı adı alınmış, ürün siparişte)

  5xx → sunucu hata yaptı
  - 500: beklenmeyen bir hata (koddaki bir bug)

  Kim dönüyor?
  - 401 ve 403'ü Security dönüyor, istek controller'a hiç ulaşmıyor
  - 400, 404, 409 ve 500'ü GlobalExceptionHandler dönüyor

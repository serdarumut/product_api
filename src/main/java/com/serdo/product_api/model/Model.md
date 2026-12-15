Model yani entitiyler veritabanındaki bir tablonun java karşılığı olarak geçmektedir. Her nesneye bir satır her alana da bir sütun diyebiliriz. 

Hibernate bu sınıflara bakıp tabloları kendisi oluşturuyor.

@Entitiy ->  Bu bir tablo demek
@Getter @Setter -> Lomboklar oto get set üretiyorlar
@Id -> birincil anahtar
@GeneretadValude -> Id'yi veritabanı veriyor biz null bırakıyoruz.
@NoArgsConstructor -> Hibernate önce boş nesne yaratıp alanları sonra dolduruyor. Boş constructor şarttır.

@ManyToOne -> Çok ürün bir kategori
fetch = LAZY -> Ürünü çekerken kategoriyi hemen yükleme gerekince yükle mantığı.
        Eager -> Her üründe her kategory gelirdi gereksiz masraf

@Version -> Stok eksiye düşmesin diye aynı anda son laptopu iki kişi alırsa önce commit eden versiyon 2 oluyor, kazanıyor. İkincinin where versiyon=1 şartı artık tutmuyor.

@OneToMany -> Bir siparişin birden çok satırı var.
cascade = ALL Siarpişe yapılan işlem satırlarına da yapılıyor. Tek save(order) satırları da kaydediyor ya da delete(order) satırları da siliyor.



Aklında Kalsın : 
1. mappedBy'ı silsen? → Hibernate gereksiz bir ara tablo oluşturur. 
2. cascade'i silsen? → save(order) satırları kaydetmez.
3. addItem'deki setOrder(this)'i silsen? → satırlar order_id = null ile kaydedilir, siparişe bağlanmaz. 
4. LAZY'yi silsen? → hata almazsın ama ürünü her çektiğinde kategori de gelir, N+1 riski. 
5. EnumType.STRING yerine varsayılan? → sıra numarası kaydedilir, enum'un sırası değişirse roller karışır.


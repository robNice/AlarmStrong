# Yardım

Alarmstrong (“Al Armstrong” diye okunur), Home Assistant'taki Alarmo alarm sisteminizi kontrol eder: durumunu görün, kurun, devre dışı bırakın ve giriş gecikmesinde veya alarmda uyarı alın. Uygulama, arada başka bir sunucu olmadan doğrudan Home Assistant'ınızla iletişim kurar.

[toc] İçindekiler

## Kurulum

Alarmo entegrasyonu ayarlanmış bir Home Assistant'a ihtiyacınız var. Geri kalan her şey, sağ üstteki dişli simgesiyle açılan ayarlarda yapılır. Değişiklikler ancak “Kaydet” seçeneğine dokunduğunuzda geçerli olur.

### Home Assistant bağlantısı

![Bağlantı sekmesi](settings_connection.webp)

- Home Assistant URL'si: web tarayıcısında da açtığınız adres; http:// veya https:// ve gerekiyorsa bağlantı noktası ile.
- Uzun ömürlü erişim anahtarı: Home Assistant'ta profilinizde “Güvenlik” altında oluşturun. Home Assistant anahtarı yalnızca bir kez gösterir, bu yüzden hemen kopyalayın.
- “Bağlantıyı test et” ikisini de kontrol eder ve kaç Alarmo paneli bulunduğunu söyler.
- Alanların yanındaki (i) bunları ayrıntılı olarak açıklar.

### Paneller ve tema

![Görünüm sekmesi](settings_display.webp)

- “Görünüm” sekmesinde açık veya koyu temayı seçer ya da sistem ayarını kullanırsınız.
- Alarmo panelleri bunun altındadır. Bir panel ya tek bir bölgedir ya da tüm bölgeleri birleştiren ana paneldir (master). Kontrol etmek istediğiniz her paneli işaretleyin.
- Sırayı değiştirmek için paneli tutamacından sürükleyin.
- Kalem simgesiyle bir panele kendi adını ve simgesini verirsiniz. Home Assistant'taki adı değişmez. Home Assistant'ta panel eklendiğinde, yeniden adlandırıldığında veya kaldırıldığında Alarmstrong bunu kendiliğinden uygular. İşaretlemediğiniz bir panel öyle kalır.

## Uygulamanın kullanımı

### Genel bakış

![Genel bakış](main.webp)

- Her panelin, durumunu gösteren bir kartı vardır: yeşil devre dışı, mavi kurulu, turuncu gecikme, kırmızı alarm anlamına gelir.
- Düğmelerle modu seçersiniz. Alarmo'da o panel için ayarlanmış modlar sunulur.
- Sistem kuruluyken doğrudan başka bir moda geçebilirsiniz. Geri sayım veya alarm sırasında yalnızca “Devre dışı bırak” vardır.
- Ayrıntı sayfasını açmak için karta dokunun. Yana kaydırabilir veya alttaki noktalara da dokunabilirsiniz; noktalar her panelin durumunu kendi rengiyle gösterir.
- Yalnızca bir panel seçtiyseniz doğrudan onun ayrıntı sayfasını görürsünüz.

### Ayrıntı sayfası

![Ayrıntı sayfası](detail.webp)

- Durumun altında panelin sensörleri yer alır: açık mı kapalı mı oldukları ve Alarmo'nun onları hangi modlarda izlediği.
- “Son olaylar” son 7 günün geçmişini açar; Alarmo biliyorsa kişinin adı da görünür.

### Kod girme

![Tuş takımı](code.webp)

Kod gerekip gerekmediği Alarmo'da kurma, devre dışı bırakma ve mod değiştirme için ayrı ayrı ayarlanır. Alarmstrong kodu yalnızca Alarmo istediğinde sorar ve hiçbir zaman saklamaz.

### Açık sensörler

![Açık sensör uyarısı](open_sensors.webp)

Açık bir pencere veya kapı alarmın kurulmasını engelliyorsa uygulama ilgili sensörleri gösterir. Bunları kapatıp yeniden deneyin veya “Yine de kur” seçeneğine dokunun. Açık sensörler bu durumda izlenmez. Alarmo, çıkış gecikmesinin sonunda sensörleri yeniden kontrol eder; bu nedenle mesaj ancak o zaman da görünebilir. Mesaj yalnızca alarmı kurduğunuz cihazda görünür.

### Ana panel ve bölgeler

Bir bölge tetiklendiğinde Alarmo'nun ana paneli de tetiklenir. Yalnızca bölgeyi devre dışı bırakırsanız, başka bir bölge kurulu olduğu sürece ana panel tetiklenmiş kalır. Alarmstrong bu durumda ana panelin de devre dışı bırakılıp bırakılmayacağını sorar. “Davranış” sekmesinde bunun otomatik yapılmasını sağlayabilirsiniz. Ana paneli devre dışı bırakmak her zaman tüm bölgeleri devre dışı bırakır.

## Giriş gecikmesi ve alarm

![Tam ekran alarm](alarm.webp)

- Biri alarmı devre dışı bırakmadan içeri girerse giriş gecikmesi başlar. Telefon ses, titreşim ve geri sayımla uyarır.
- Alarm tetiklendiğinde telefon kendi sesiyle çalar ve isterseniz alarmı kilit ekranında gösterir.
- Sesi telefondan kapatabilirsiniz. Evdeki alarm sistemi, siz devre dışı bırakana kadar çalmaya devam eder.

### Sesler ve davranış

![Davranış sekmesi](settings_behavior.webp)

- Uyarının ve alarmın, seçip test edebileceğiniz ayrı sesleri vardır.
- “Sessiz modda da çal” sesi alarm ses düzeyinde çalar. “Rahatsız Etmeyin” modunda bunun için alarmlara izin verilmiş olmalıdır.
- “Kilit ekranında göster” alarm tetiklendiğinde ekranı açar.

### Arka planda izleme

Uyarılar ve alarmlar uygulama kapalıyken de gelsin diye Alarmstrong, Home Assistant bağlantısını açık tutar. Android bunun için sessiz ve kalıcı bir bildirim gösterir. Bildirimlere izin verin ve Alarmstrong için pil optimizasyonunu kapatın; aksi hâlde bir uyarı çok geç gelebilir. Telefonunuz, siz dışarıdayken de Home Assistant'a ulaşabilmelidir.

Yalnızca telefona güvenmeyin: ağ yoksa, pil bittiyse veya telefon kapalıysa uyarı gelmez. Uygulama bir sirenin yerini tutmaz.

## Yapılandırmayı paylaşma

![Paylaş sekmesi](settings_share.webp)

- “Dışa aktar” adresi, anahtarı ve panelleri, seçtiğiniz bir parolayla şifrelenmiş bir dosyaya kaydeder.
- “İçe aktar” dosyayı başka bir cihazda okur. Ardından “Kaydet” seçeneğine dokunun.
- Dosyayı ve parolayı yalnızca alarm sisteminizi kontrol etmesine izin verdiğiniz kişilere verin. Alarm kodları hiçbir zaman dosyada yer almaz.

## Widget

- Bir panel, widget olarak ana ekrandan ve kilit ekranında widget sunan telefonlarda kilit ekranından da kontrol edilebilir. İstediğiniz her panel için bir widget ekleyin. Eklerken temasını, kartın rengini ve opaklığını ve metin rengini de seçersiniz. Samsung telefonlar bunu kilit ekranında sunmaz.
- Eklemek için ana ekranda boş bir yere basılı tutun, “Widget'lar”ı ve ardından Alarmstrong'u seçin.
- Kod gerekmiyorsa ve telefon kilitliyse, widget devre dışı bırakmadan veya modu değiştirmeden önce telefonun kilidini açmanızı ister. Kurma hemen çalışır.
- Açık sensörler kurmayı engelliyorsa widget bunu bildirir. Sensörleri görmek ve isterseniz yine de kurmak için mesaja dokunun.
- Arka planda izleme açıkken widget her zaman günceldir. Kapalıyken durumun en son ne zaman bilindiğini gösterir ve dokunarak yenilenebilir.

<!-- Watch app: not on Google Play yet
## Saat

![Saatte Alarmstrong](watch.webp)

- Alarmstrong, Wear OS saatler için de vardır. Saatte ayarlanacak bir şey yoktur: bağlantı ve paneller telefondan gelir.
- Durumu görür, alarmı kurar ve gerekirse kodla devre dışı bırakırsınız. Paneli değiştirmek için yana kaydırın.
- Saat Home Assistant'a kendisi ulaşamıyorsa her şey telefon üzerinden yürür. Bu durumda “Telefon üzerinden” yazısını gösterir.
- Giriş gecikmesinde ve alarmda saat bileğinizde titreşir. Bu uyarılar telefondan gelir; bu yüzden telefonda arka planda izleme açık olmalıdır. Saatte veya telefonda sessize almak ikisini de durdurur.
-->

## Bir şey çalışmıyorsa

- Bağlantı yok: adresi ve anahtarı “Bağlantıyı test et” ile kontrol edin. Yalnızca evde çalışıyorsa adrese dışarıdan ulaşılamıyordur.
- Panel bulunamadı: Alarmo, Home Assistant'ta yüklü olmalı ve en az bir modu ayarlanmış olmalıdır.
- Uyarılar geç geliyor veya hiç gelmiyor: “Davranış” sekmesinde arka planda izlemeyi, bildirimleri ve pil optimizasyonunu kontrol edin. Bazı üreticilerin Android ayarlarında ek güç tasarrufu özellikleri vardır.
- “Alarmo bu işleme izin vermiyor”: kod bu işlem için geçerli değildir veya mod bu panel için ayarlanmamıştır.

## Gizlilik

Alarmstrong veri toplamaz ve reklam içermez. Anahtar cihazınızda şifrelenmiş olarak saklanır, alarm kodları ise hiçbir zaman saklanmaz. Metnin tamamını ayarların en altındaki “Gizlilik politikası” ile açabilirsiniz.

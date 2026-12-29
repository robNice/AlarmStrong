# Yardım

Alarmstrong (“Al Armstrong” diye okunur) ile Home Assistant'taki Alarmo alarm sisteminizi kontrol edersiniz. Uygulama size sistemin durumunu gösterir ve sistemi kurmanızı veya devre dışı bırakmanızı sağlar. Giriş gecikmesi başladığında veya alarm tetiklendiğinde telefonunuz sizi uyarır. Uygulama bunun için doğrudan Home Assistant'ınıza bağlanır ve başka bir sunucu kullanmaz.

[toc] İçindekiler

## Kurulum

Alarmo entegrasyonu ayarlanmış bir Home Assistant'a ihtiyacınız var. Geri kalan her şey, sağ üstteki dişli simgesiyle açılan ayarlarda yapılır. Değişiklikler ancak “Kaydet” seçeneğine dokunduğunuzda geçerli olur.

### Home Assistant bağlantısı

![Bağlantı sekmesi](settings_connection.webp)

- Home Assistant URL'si: web tarayıcısında da açtığınız adres; http:// veya https:// ve gerekiyorsa bağlantı noktası ile.
- Uzun ömürlü erişim anahtarı: Home Assistant'ta profilinizde “Güvenlik” altında oluşturun. Home Assistant anahtarı yalnızca bir kez gösterdiği için onu hemen kopyalayın. Kullanıcının bunun için yönetici haklarına ihtiyacı yoktur.
- “Bağlantıyı test et” ikisini de kontrol eder ve kaç Alarmo paneli bulunduğunu söyler. Bunlardan birini değiştirdiyseniz uygulama “Kaydet” seçeneğine dokunduğunuzda da bağlantıyı kontrol eder ve yalnızca bağlantı çalışıyorsa kaydeder.
- Alanların ayrıntılı açıklamasını yanlarındaki (i) simgesine dokunarak bulabilirsiniz.

### Paneller ve tema

![Görünüm sekmesi](settings_display.webp)

- “Görünüm” sekmesinde açık veya koyu temayı seçer ya da sistem ayarını kullanırsınız.
- Alarmo panelleri bunun altındadır. Bir panel ya tek bir bölgedir ya da tüm bölgeleri birleştiren ana paneldir (master). Kontrol etmek istediğiniz her paneli işaretleyin.
- Sırayı değiştirmek için paneli tutamacından sürükleyin.
- Kalem simgesiyle bir panele kendi adını ve simgesini verebilirsiniz. Home Assistant'taki adı değişmez. Home Assistant'ta panel eklendiğinde, yeniden adlandırıldığında veya kaldırıldığında Alarmstrong bu değişikliği kendiliğinden alır. İşaretlemediğiniz bir panel öyle kalır.

## Uygulamanın kullanımı

### Genel bakış

![Genel bakış](main.webp)

- Her panelin, rengiyle durumu gösteren bir kartı vardır. Yeşil devre dışı, mavi ise kurulu anlamına gelir; turuncu bir gecikmeyi, kırmızı da alarmı gösterir.
- Düğmelerle, Alarmo'da o panel için ayarlanmış modlardan birini seçersiniz.
- Sistem kuruluyken doğrudan başka bir moda geçebilirsiniz. Geri sayım veya alarm sırasında yalnızca “Devre dışı bırak” vardır.
- Ayrıntı sayfasını açmak için karta dokunun. Yana kaydırabilir veya her panelin durumunu yine renkle gösteren alttaki noktalara da dokunabilirsiniz.
- Yalnızca bir panel seçtiyseniz doğrudan onun ayrıntı sayfasını görürsünüz.

### Ayrıntı sayfası

![Ayrıntı sayfası](detail.webp)

- Durumun altında panelin sensörlerini bulursunuz. Burada sensörlerin açık mı kapalı mı olduğunu ve Alarmo'nun onları hangi modlarda izlediğini görebilirsiniz.
- “Son olaylar” son 7 günün geçmişini açar. Alarmo sistemi kimin kullandığını biliyorsa kişinin adı da gösterilir.

### Geçmişteki sensörler

“Son olaylar” bir panelin ne zaman kurulduğunu veya devre dışı bırakıldığını ve ne zaman alarm verildiğini gösterir. Alarm durumunda, alarmı tetikleyen sensör de gösterilir. İsterseniz tek tek sensörlerin ayrıntılı geçmişini de açabilirsiniz. Böylece örneğin bir kapının ne zaman açılıp kapandığını veya ne zaman hareket algılandığını da görürsünüz. Bu özellik varsayılan olarak kapalıdır. İstediğiniz her sensör için Home Assistant'ta bir etiketle açabilirsiniz:

- Home Assistant'ta “Ayarlar > Alanlar, etiketler ve bölgeler” sayfasını açın ve adı tam olarak “Alarmstrong History” olan bir etiket oluşturun.
- Sensörü açın ve etiketi sensörün ayarlarında ekleyin. Cihaza verilen etiket dikkate alınmadığı için etiketin varlığın kendisinde olması gerekir.
- Uygulama değişikliği hemen uygular ve sensörü bu Home Assistant'ı kullanan tüm telefonlarda gösterir. Etiketi kaldırırsanız sensör geçmişten yeniden kaybolur.
- Bir sensör YAML'de “unique_id” olmadan tanımlandıysa Home Assistant ona etiket veremez. Bu durumda önce bir “unique_id” ekleyin.
- Uygulama ne gösterirse göstersin, Home Assistant tüm sensörleri kaydetmeye devam eder. Bunu istemiyorsanız sensörleri Home Assistant'ta kaydın dışında bırakın.

### Kod girme

![Tuş takımı](code.webp)

Kurmak, devre dışı bırakmak veya mod değiştirmek için kod gerekip gerekmediğini Alarmo'da belirlersiniz. Alarmstrong kodu yalnızca Alarmo istediğinde sorar. Kod saklanmaz.

### Açık sensörler

![Açık sensör uyarısı](open_sensors.webp)

Açık bir pencere veya kapı alarmın kurulmasını engelliyorsa uygulama size bunun hangi sensörlerden kaynaklandığını gösterir. Bunları kapatıp yeniden deneyebilir veya “Yine de kur” seçeneğine dokunabilirsiniz. Bu durumda açık sensörler izlenmez. Alarmo, çıkış gecikmesinin sonunda sensörleri yeniden kontrol ettiği için mesaj ancak o zaman da görünebilir. Mesaj yalnızca alarmı kurduğunuz cihazda görünür.

### Ana panel ve bölgeler

Bir bölge alarm verdiğinde Alarmo'nun ana paneli de her zaman tetiklenir. Ardından yalnızca bölgeyi devre dışı bırakırsanız, başka bir bölge hâlâ kurulu olduğu sürece ana panel tetiklenmiş kalır. Alarmstrong bu durumda ana paneli de devre dışı bırakmak isteyip istemediğinizi sorar. “Davranış” sekmesindeki bir ayarla bunun otomatik yapılmasını sağlayabilirsiniz. Ana paneli devre dışı bıraktığınızda onunla birlikte tüm bölgeler de devre dışı kalır.

## Giriş gecikmesi ve alarm

![Tam ekran alarm](alarm.webp)

- Sistem kuruluyken biri eve girerse giriş gecikmesi başlar. Telefonunuz bu durumda bir uyarı sesi çalar, titreşir ve geri sayım gösterir.
- Alarm tetiklendiğinde telefon ayrı bir sesle çalar. İsterseniz alarm kilit ekranında da gösterilir. Bunu giriş gecikmesi ve geri sayımı için de açabilirsiniz.
- Sesi telefondan kapatabilirsiniz. Evdeki alarm ise siz sistemi devre dışı bırakana kadar devam eder.

### Sesler ve davranış

![Davranış sekmesi](settings_behavior.webp)

- Uyarı ve alarm için ayrı birer ses seçip test edebilirsiniz.
- “Sessiz modda da çal” sesi alarm ses düzeyinde çalar. “Rahatsız Etmeyin” modunda bunun için alarmlara izin verilmiş olmalıdır.
- “Kilit ekranında göster” giriş gecikmesi sırasında veya alarm tetiklendiğinde ekranı açar. Bunu her iki durum için ayrı ayrı ayarlayabilirsiniz.

### Arka planda izleme

Uyarılar ve alarmlar uygulama kapalıyken de gelsin diye Alarmstrong, Home Assistant bağlantısını açık tutar. Android bunun için sessiz ve kalıcı bir bildirim gösterir. Hiçbir uyarının geç kalmaması için bildirimlere izin verin ve Alarmstrong için pil optimizasyonunu kapatın. Telefonunuz, siz evden uzaktayken de Home Assistant'a ulaşabilmelidir.

Lütfen yalnızca telefona güvenmeyin. Telefonun ağ bağlantısı yoksa, pili bittiyse veya telefon kapalıysa uyarı almazsınız. Bu nedenle uygulama bir sirenin yerini tutmaz.

## Yapılandırmayı paylaşma

![Paylaş sekmesi](settings_share.webp)

- “Dışa aktar” adresi, anahtarı ve panelleri, seçtiğiniz bir parolayla şifrelenen bir dosyaya kaydeder.
- “İçe aktar” dosyayı başka bir cihazda okur. Ardından “Kaydet” seçeneğine dokunun.
- Dosyayı ve parolayı yalnızca alarm sisteminizi kontrol etmesine izin verdiğiniz kişilere verin. Alarm kodlarınız dosyada yer almaz.

## Widget

- Bir widget ile paneli doğrudan ana ekrandan kontrol edebilirsiniz. Telefonunuz kilit ekranında widget destekliyorsa onu orada da kullanabilirsiniz. Samsung telefonlarda bu mümkün değildir. Her panel için ayrı bir widget ekler ve widget'ın temasını, metin rengini, kartın rengini ve opaklığını ayarlayabilirsiniz.
- Eklemek için ana ekranda boş bir yere basılı tutun, “Widget'lar”ı ve ardından Alarmstrong'u seçin.
- Kod gerekmiyorsa ve telefon kilitliyse, widget ile devre dışı bırakmadan veya modu değiştirmeden önce telefonun kilidini açmanız gerekir. Kurma, telefon kilitliyken de çalışır.
- Açık sensörler kurmayı engelliyorsa widget bir mesaj gösterir. Hangi sensörlerin açık olduğunu görmek için mesaja dokunun. Oradan isterseniz yine de kurabilirsiniz.
- Arka planda izleme açık olduğu sürece widget her zaman günceldir. Aksi hâlde durumun ne zamana ait olduğunu gösterir ve dokunarak onu yenileyebilirsiniz.

<!-- Watch app: not on Google Play yet
## Saat

![Saatte Alarmstrong](watch.webp)

- Alarmstrong, Wear OS saatler için de vardır. Saat, bağlantıyı ve panelleri telefondan aldığı için saatte hiçbir şey ayarlamanız gerekmez.
- Saat, sistemin durumunu gösterir ve sistemi kurmanızı veya devre dışı bırakmanızı sağlar. Kod gerekiyorsa bunu saatte girersiniz. Paneli değiştirmek için yana kaydırın.
- Saat Home Assistant'a kendisi ulaşamıyorsa telefonun bağlantısını kullanır ve “Telefon üzerinden” yazısını gösterir.
- Saat, giriş gecikmesi sırasında ve alarm tetiklendiğinde titreşir. Bu uyarılar telefondan geldiği için telefonda arka planda izleme açık olmalıdır. İki cihazdan birini sessize alırsanız diğeri de susar.
-->

## Bir şey çalışmıyorsa

- Bağlantı yok: adresi ve anahtarı “Bağlantıyı test et” ile kontrol edin. Yalnızca evde çalışıyorsa adrese dışarıdan ulaşılamıyordur.
- Panel bulunamadı: Alarmo, Home Assistant'ta yüklü olmalı ve en az bir modu ayarlanmış olmalıdır.
- Uyarılar geç geliyor veya hiç gelmiyor: “Davranış” sekmesinde arka planda izlemeyi, bildirimleri ve pil optimizasyonunu kontrol edin. Bazı üreticilerin Android ayarlarında ek güç tasarrufu özellikleri vardır.
- “Alarmo bu işleme izin vermiyor”: kod bu işlem için geçerli değildir veya mod bu panel için ayarlanmamıştır.

## Gizlilik

Alarmstrong veri toplamaz ve reklam içermez. Anahtarınız cihazınızda şifrelenmiş olarak saklanır. Uygulama alarm kodlarını saklamaz. Metnin tamamını ayarların en altındaki “Gizlilik politikası” bölümünde bulabilirsiniz.

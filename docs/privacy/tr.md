# Gizlilik politikası

[العربية](ar.md) | [Dansk](da.md) | [Deutsch](de.md) | [Ελληνικά](el.md) | [English](../../PRIVACY.md) | [Español](es.md) | [Suomi](fi.md) | [Français](fr.md) | [Íslenska](is.md) | [Italiano](it.md) | [日本語](ja.md) | [한국어](ko.md) | [Norsk bokmål](nb.md) | [Nederlands](nl.md) | [Polski](pl.md) | [Português](pt.md) | [Português (Brasil)](pt-BR.md) | [Русский](ru.md) | [Svenska](sv.md) | **Türkçe** | [Українська](uk.md)

## 1. Genel

Alarmstrong, Home Assistant'taki bir Alarmo alarm sistemini kontrol eder. Geliştirici, kullanıcıların kişisel verilerini toplamaz, saklamaz ve işlemez.

## 2. Ağ iletişimi

Uygulama yalnızca kullanıcının ayarladığı Home Assistant sunucusuyla iletişim kurar. Alarm sistemini kontrol etmek ve izlemek için gerekenleri aktarır: erişim anahtarı, komutlar, girilen alarm kodu ile panellerin ve sensörlerinin durumları ve geçmişi.

https:// ile başlayan bir adreste bu iletişim şifrelenir. http:// ile başlayan bir adreste şifrelenmez; uygulama böyle bir adres kullanılmadan önce uyarır.

Arka planda izleme açıksa uygulama kapalıyken de bu bağlantıyı açık tutar.

## 3. Cihazdaki veriler

- Home Assistant sunucusunun adresi
- Android Keystore'daki bir anahtarla şifrelenmiş erişim anahtarı
- seçilen paneller, adları ve simgeleri, panellerin bilinen son durumu (widget'lar için) ile uygulamanın ayarları

Alarm kodları hiçbir zaman saklanmaz. Geçmiş yalnızca gösterilmek için yüklenir ve saklanmaz.

Dışa aktarılan bir yapılandırma; adresi, anahtarı ve panelleri kullanıcının seçtiği parolayla şifrelenmiş olarak içerir. Dosyanın nerede saklanacağına ve kime verileceğine kullanıcı karar verir.

Alarmstrong yüklü bir saat eşlenmişse telefon; adresi, anahtarı, seçilen panelleri ve süren uyarıları Google Play Hizmetleri (Wear OS) aracılığıyla bu saate gönderir. Saat Home Assistant'a kendisi ulaşamadığı sürece durumlar, komutlar ve girilen alarm kodu da bu yolla telefon üzerinden iletilir. Saat, anahtarı şifrelenmiş olarak saklar ve alarm kodlarını hiçbir zaman saklamaz.

## 4. İzinler

- Ağ: Home Assistant bağlantısı
- Bildirimler, tam ekran gösterim ve titreşim: giriş gecikmesi ve alarm uyarısı
- Ön plan hizmeti, cihaz açıldıktan sonra başlatma, pil optimizasyonundan muafiyet: arka planda izleme

## 5. Üçüncü taraflar

Uygulama analiz aracı ve reklam içermez. Ayarlardaki Ko-fi bağlantısı web tarayıcısını yalnızca onaydan sonra açar; orada Ko-fi'nin gizlilik politikası geçerlidir.

## 6. Değişiklikler

Uygulama veya yasal gereklilikler değiştiğinde bu gizlilik politikası güncellenebilir.

## 7. İletişim

Gizlilikle ilgili sorular: alarmstrong@robnice.de

# Çatı Serçesi

Anime çizimli, yandan görünen çatı koşusu oyunu. 99 seviye, 4 harita ve boss, yarış modu, Aura Farm ve çarşı içerir. Rakipler ve pazar tüccarları bilgisayar kontrollüdür, kayıtlar oyuncunun cihazında tutulur.

## Oynamak

`oyun/index.html` dosyasını tarayıcıda aç. Kurulum gerekmez.

- Dokun veya boşluk: zıpla. Havada tekrar: kanat çırp. Basılı tut: süzül.

## Klasörler

- `oyun/`: oyunun tamamı, tek dosya
- `android/`: Android kabuğu, ikonlar, mağaza görselleri ve derleme betiği

## Android derlemesi

1. JDK 17+, Python 3, `aapt2`, `apksigner`, `zipalign`, `r8.jar`, `bundletool.jar` ve bir `android.jar` (API 23+) gerekir. `aapt2`, `r8.jar` ve `bundletool.jar` dosyalarını `android/araclar/` içine koy.
2. İmza anahtarını (`yukleme-anahtari.jks`) ve `imza.properties` dosyasını `android/` içine koy. `imza.properties` içeriği: `DEPO=yukleme-anahtari.jks`, `ANAHTAR=yukleme`, `SIFRE=...` (her biri ayrı satırda).
3. `android/derle.sh` komutunu çalıştır. Çıktılar `android/cikti/` içine yazılır.

APK'da yönetici paneli açıktır (deneme için), AAB'de kapalıdır. Her yeni sürümde `AndroidManifest.xml` içindeki `versionCode` artmalıdır.

İmza anahtarını ve şifresini depoya ekleme.

# Kilit Ekranı

Nothing Phone (1) ve Phone (3a) için, az kaynak tüketen canlı kilit ekranı uygulaması.
Kendi fotoğraflarını ve videolarını ya da hazır desenleri kilit ekranına koyar.

Kotlin, OpenGL ES 3.0 (GLSL), Media3 ve Jetpack Compose kullanır. İnternet ve galeri izni istemez.

## İndirme

APK dosyası [Releases](https://github.com/Asedwa/kilit-ekrani-canli-duvar-kagidi/releases/latest) sayfasında. Android 14 veya üstü gerekir.

## Özellikler

- **Fotoğraf:** kaydırıp yakınlaştırarak yerleştirme; sabit, yakınlaşarak ya da noktalardan belirerek açılma.
- **Video:** en çok 10 saniyelik bölüm seçme ve kırpma; bir kez ya da sürekli oynatma.
- **Desenler:** 23 hazır desen (Nokta, Işıma, Halka, Dalga, Yörünge, Ay, Kutup ışığı, İpek, Lav, Yıldız, Ufuk, Yağmur, Nabız, Sarmal, Yükselti, Petek, Karo, Ekolayzır, Radar, Ağ, Işın, Mors, Hare); beş vurgu rengi.
- **Ayarlar:** animasyon hızı ve akıcılık (24, 30 veya 60 kare).

## Kaynak kullanımı

- Animasyon ekran açılınca oynar, bitince ne kare çizilir ne video çözülür.
- İlk kare ekran kapalıyken hazırlanır; ekran açılırken eski kare veya siyahlık görünmez.
- Videolar bir kez ekran boyutuna, 30 kareye ve H.265'e çevrilir, sesi silinir.
- Arayüz ayrı süreçte çalışır; uygulamadan çıkınca belleği duvar kağıdına yük olmaz.
- Pil tasarrufu açıkken sabit kare gösterilir.

## Yalnızca kilit ekranında kullanma

Android canlı duvar kağıdını yalnızca kilit ekranına koyma seçeneği sunmuyor. Bunun yerine:

1. Uygulamada **Kilit ekranına uygula**'ya bas, sistem ekranında **Ana ekran ve kilit ekranı**'nı seç.
2. Ana ekranını telefonun kendi duvar kağıdı ayarından değiştir. Kilit ekranı canlı kalır.

## Derleme

JDK 17 ve Android SDK 35 gerekir. En düşük sürüm Android 14'tür.

```bash
./gradlew testDebugUnitTest assembleRelease
```

APK `app/build/outputs/apk/release/app-release.apk` yolunda oluşur ve yerel hata ayıklama anahtarıyla imzalanır.

Ayrıntılar: [tasarım dosyası](docs/superpowers/specs/2026-12-23-kilit-ekrani-canli-duvar-kagidi-design.md)

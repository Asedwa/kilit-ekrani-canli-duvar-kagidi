# Kilit ekranı canlı duvar kağıdı

Nothing Phone (1) ve Phone (3a) için, az kaynak tüketmeyi hedefleyen canlı duvar kağıdı uygulaması.
Kotlin, OpenGL ES 3.0 (GLSL) ve Media3 kullanır.

**Durum:** Geliştirme aşamasında. Şu an yalnızca `deneme/` klasöründeki test uygulaması var.

## Nasıl çalışıyor

- Animasyon ekran açılınca birkaç saniye oynar, sonra yeni kare çizilmez.
- Ekran kapanınca çizim ve video kod çözme durur.
- Duvar kağıdı önce iki ekrana uygulanır, ardından ana ekrana sabit görsel konur. Böylece canlı olan
  yalnızca kilit ekranında kalır. Bu yol Android 15 emülatöründe doğrulandı.

Ayrıntılar: [tasarım dosyası](docs/superpowers/specs/2026-12-23-kilit-ekrani-canli-duvar-kagidi-design.md)

## Derleme

JDK 17 ve Android SDK 35 gerekir. En düşük sürüm Android 14'tür.

```bash
cd deneme
./gradlew assembleDebug
```

APK `deneme/app/build/outputs/apk/debug/app-debug.apk` yolunda oluşur.

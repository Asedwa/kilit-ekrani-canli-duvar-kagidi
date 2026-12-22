# Kilit ekranı canlı duvar kağıdı: tasarım

Durum: 2026-12-23'te onaylandı.

## Amaç

Nothing Phone (1) ve Phone (3a) için kilit ekranında çalışan canlı duvar kağıdı uygulaması.
Öncelikler: telefonu kastırmamak, en az kaynak tüketmek, yüksek görüntü kalitesi.

## Kapsam

- Nothing tarzı 3 hazır desen: siyah-beyaz, nokta desenli, kırmızı vurgulu.
- Kullanıcının kendi videosunu duvar kağıdı yapabilmesi.
- Ayar ekranı: tema, renk, hız ve "Tasarruf / Dengeli / Kalite" seçimi.

Kapsam dışı: Always-On Display (Android normal uygulamalara açmıyor), reklam, internet izni,
sürekli çalışan arka plan servisi, video sesi.

## Hedef cihazlar

| | Phone (1) | Phone (3a) |
|---|---|---|
| Android | 15 (Nothing OS 3.2) | 16 (Nothing OS 4.0) |
| Ekran | 2400x1080, 120 Hz | 2392x1080, 120 Hz |
| Çip | Snapdragon 778G+ | Snapdragon 7s Gen 3 |

En düşük sürüm: Android 14 (API 34). `Engine.getWallpaperFlags()` bu sürümde geldi.

## Yaklaşımlar

1. **Kotlin + GLSL (OpenGL ES 3.0), video için Media3: seçildi.** Çözünürlük, FPS ve bellek kontrolü tam.
2. Kotlin + AGSL: daha az kod, ama ara katman ve bellek kontrolü daha az.
3. C++ + Vulkan: en düşük seviye kontrol; yük GPU'da olduğundan kazancı karmaşıklığına değmiyor.

## Kilit ekranı davranışı

Standart Android 15 ekranı canlı duvar kağıdı için "yalnızca kilit ekranı" sunmuyor (emülatörde görüldü).

- **Asıl yol:** Canlı duvar kağıdı sistem ekranından iki ekrana uygulanır. Ardından uygulama
  `WallpaperManager.setBitmap(..., FLAG_SYSTEM)` ile ana ekrana kullanıcının seçtiği sabit görseli koyar;
  sistem canlı olanı yalnızca kilitte bırakır. Android 15 emülatöründe doğrulandı (2026-12-23),
  Phone (1) ve Phone (3a) üzerinde henüz denenmedi.
- **B planı:** Nothing OS buna izin vermezse duvar kağıdı kilitte oynar, ana ekranda sabit durur.

## Oynatıcılar

Ortak arayüzü olan iki oynatıcı; yalnızca seçili olan belleğe yüklenir.

**Desen**
- Ekran açılınca 30 FPS'te 3-5 saniye oynar, yavaşlayarak durur; sonra yeni kare çizilmez.
- Yumuşak desenler yarı çözünürlükte, keskin detaylar tam çözünürlükte çizilir.
- Renk bantlaşmasına karşı hafif gren. Saatin arkası sade kalır.

**Video**
- Android fotoğraf seçicisiyle alınır, galeri izni istenmez.
- Kullanıcı ekrana göre kırpar ve en fazla 10 saniye seçer; önizlemede saat görünür.
- Bir kez dönüştürülür: ekran çözünürlüğü, 30 FPS, H.265, sessiz, HDR ise SDR'ye.
  Sonuç uygulamanın kendi klasöründe saklanır (10 saniye yaklaşık 10 MB).
- "Bir kez oynat" (varsayılan): son karede donar, kod çözücü kapanır.
- "Döngü": kilit ekranı açık kaldıkça oynar.

- Son kare dönüştürme sırasında ayrıca görsel olarak saklanır. Denemede sabit kareyi videodan
  çıkarmak emülatörde 3,5 saniye sürdü.

**Ortak kurallar**
- Ekran kapanınca veya duvar kağıdı görünmeyince çizim ve kod çözme hemen durur.
- Pil tasarrufu açıkken sabit kare gösterilir.

## Hedefler (ölçülecek)

- Animasyon bitince sıfır çizim
- Kare başına 8 ms altı GPU süresi
- 10 MB altı APK
- Pil etkisi iki telefonda sabit duvar kağıdıyla karşılaştırılır

## Sıra

1. Deneme uygulaması: kilit ekranı seçeneği, ekran açılırken siyah kare veya gecikme.
2. Sonuca göre ana uygulamanın ayrıntılı uygulama planı.
3. Desen oynatıcısı, video oynatıcısı, ayar ekranı.
4. İki telefonda ölçüm, tek APK teslimi.

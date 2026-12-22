# Kilit ekranı canlı duvar kağıdı: tasarım

Durum: 2026-12-23'te onaylandı.

## Amaç

Nothing Phone (1) ve Phone (3a) için kilit ekranında çalışan canlı duvar kağıdı uygulaması.
Öncelikler: telefonu kastırmamak, en az kaynak tüketmek, yüksek görüntü kalitesi.

## Kapsam

- Nothing tarzı 23 hazır desen: koyu zemin, sade çizgi ve noktalar, tek vurgu rengi.
- Kullanıcının kendi fotoğrafını ve videosunu duvar kağıdı yapabilmesi.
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

- **Asıl yol:** Canlı duvar kağıdı sistem ekranından iki ekrana uygulanır. Kullanıcı ana ekranını
  telefonun kendi duvar kağıdı ayarından değiştirir; sistem canlı olanı yalnızca kilitte bırakır.
  Phone (1) üzerinde kullanıcı tarafından denendi, bu şekilde kalması istendi (2026-12-23).
- Ana ekran değiştirilmediyse duvar kağıdı kilitte oynar, ana ekranda sabit durur.

## Oynatıcılar

Ortak arayüzü olan iki oynatıcı (GL ve video); yalnızca seçili olan belleğe yüklenir.

**Desen**
- Ekran açılınca 30 FPS'te 3-5 saniye oynar, yavaşlayarak durur; sonra yeni kare çizilmez.
- Tek geçişte, tam çözünürlükte çizilir. Yarı çözünürlük planından vazgeçildi: Android duvar kağıdı
  yüzeyinin küçültülmesine izin vermiyor, shader'lar da ara katman gerektirmeyecek kadar hafif.
- İlk ve son kare aynıdır; yeniden oynatırken sıçrama olmaz.
- Renk bantlaşmasına karşı hafif gren. Saatin arkası sade kalır.

**Video**
- Android fotoğraf seçicisiyle alınır, galeri izni istenmez.
- Kullanıcı ekrana göre kırpar ve en fazla 10 saniye seçer; önizlemede saat görünür.
- Bir kez dönüştürülür: ekran çözünürlüğü, 30 FPS, H.265, sessiz, HDR ise SDR'ye.
  Sonuç uygulamanın kendi klasöründe saklanır (10 saniye yaklaşık 10 MB).
- "Bir kez oynat" (varsayılan): son karede donar, kod çözücü kapanır.
- "Döngü": kilit ekranı açık kaldıkça oynar.
- Saniyede bir tam kare kaydedilir; son kareye hızlı ulaşılır.
- Dik H.265 kodlanamazsa sırayla yan kayıt, H.264 ve en son küçük boyut denenir.

**Fotoğraf**
- Kırpılıp ekran boyutunda saklanır. Açılışı: sabit, yakınlaşma veya noktalardan belirme.

**Ortak kurallar**
- Ekran kapanınca veya duvar kağıdı görünmeyince çizim ve kod çözme hemen durur.
- Pil tasarrufu açıkken sabit kare gösterilir.
- İlk kare ekran kapanınca hazırlanır; açılışta eski kare veya siyahlık görünmez.
- Arayüz ayrı süreçte çalışır.

## Hedefler ve ölçümler (2026-12-23)

| Hedef | Sonuç |
|---|---|
| Animasyon bitince sıfır çizim | Emülatörde işlemci kullanımı 0 |
| Kare başına 8 ms altı GPU süresi | Phone (1), 1080x2400: 23 desenin tamamı 6 ms altında |
| 10 MB altı APK | 2,9 MB |
| Video tam boyutta ve dik | Phone (1): 1080x2400 H.265, 3 saniyelik bölüm 2,5 saniyede çevrildi |
| Pil etkisi | Henüz ölçülmedi |
| Phone (3a) | Henüz denenmedi |

## Sıra

1. Deneme uygulaması: kilit ekranı seçeneği, ekran açılırken siyah kare veya gecikme.
2. Sonuca göre ana uygulamanın ayrıntılı uygulama planı.
3. Desen oynatıcısı, video oynatıcısı, ayar ekranı.
4. İki telefonda ölçüm, tek APK teslimi.

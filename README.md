# AuraIsland v3.2.0 🏝️

> **Türkçe | English** — Samsung, Huawei (EMUI / HarmonyOS - GMS'siz), Xiaomi ve tüm Android 9–15 cihazlar için 120Hz GPU hızlandırmalı, 0 FPS boşta pil korumalı, %100 GMS'siz, **akıllı kenar kamera çapalı** (Huawei P40/P40 Pro uyumlu), **sabit `MATCH_PARENT` + `Region` dokunma pencereli**, **yatay kaydırmalı (swipe) çoklu modül geçişli** ve **iOS 26 Liquid Glass** tasarımlı açık kaynaklı Dinamik Ada uygulaması.

[![Android](https://img.shields.io/badge/Android-9%2B%20(API%2028--35)-34C759?logo=android)](https://developer.android.com)
[![Version](https://img.shields.io/badge/Release-v3.2.0-0A84FF)](https://github.com/emr9402/AuraIsland/releases/tag/v3.2.0)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-UI-4285F4)](https://developer.android.com/jetpack/compose)
[![Zero GMS](https://img.shields.io/badge/GMS%20%2F%20Firebase-Zero-success)](#-gizlilik--privacy)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

---

## 🆕 v3.2.0 Yenilikleri (What's New)

- **120Hz GPU Motoru & Sıfır Üst Ada Bozulması:** Animasyon karelerinde ve sayaç güncellemelerinde `WindowManager.updateViewLayout()` tamamen kaldırıldı. Açılma, kapanma ve damla düşüşü tamamen `graphicsLayer` + `drawWithCache` ve `SpringSpec(0.78f, 360f)` ile GPU üzerinde akar.
- **Sabit `MATCH_PARENT` Kapsayıcı + `Region` Proxy Penceresi:** `WRAP_CONTENT` kaynaklı kesilme ve klavye açıkken/kapalıyken kayma sorunu `SOFT_INPUT_ADJUST_NOTHING`, `fitInsetsTypes = 0` ve yalnızca ada sınırını kapsayan dokunma `Region` penceresiyle kökten çözüldü.
- **0 FPS Boşta Modu & AMOLED Pil Koruması:** Ekran kapandığında veya ada boştayken Compose yaşam döngüsü durdurulur (`0 FPS`, %0 GPU/CPU). Varsayılan tema `#000000` saf OLED siyah, canlı bulanıklık yalnızca açık kartta aktiftir.
- **Sabit Genişlikli Rakamlar (`tnum`) & Kamera Kilitlemesi:** Tüm sayaç, süre, pil yüzdesi ve skor değerleri `fontFeatureSettings = "tnum"` ile titremeden akar; kompakt hapta sol/sağ içerik `Modifier.weight(1f)` + `maxLines = 1` + `Ellipsis` ile kamera boşluğunun iki yanına kilitlenir.
- **Sağdaki Sekme Butonu Kaldırıldı → Yatay Kaydırma (Swipe):** Hem kompakt hapta hem geniş kartta sola/sağa kaydırarak aktif modüller arasında yumuşak geçiş yapılır.
- **Boşluksuz Kartlar & Dengeli Inter Tipografi:** Bildirim, WhatsApp ve Zil kartlarında `wrapContentHeight()` kullanılır (`15.sp SemiBold` başlık, `14.sp / 19.sp` mesaj gövdesi, `14/12 dp` boşluk). Saniye sayaçları izole edilerek tüm kartın yeniden çizimi önlendi.
- **iOS 26 Liquid Glass Eşlikçi Arayüzü:** Alt tarafta `RoundedCornerShape(32.dp)` yüzen koyu cam kapsül bar, aktif sekme altında kayan yarı saydam Liquid Glass hap göstergesi, `18.dp` ince üst ışıklı gruplanmış kartlar, cam parlaklığında Cupertino anahtarlar, `34.sp Bold` büyük başlık ve yüzen dairesel `🔍` arama butonu.
- **Sabit İmza:** `aura-release.jks` sabit imzası ve `versionCode 30200` ile `v3.1.0` üzerine sorunsuz güncellenir.

## 🆕 v3.1.0 Yenilikleri

- **Küçültülmüş Zarif iPhone Kart Oranları:** Varsayılan açık kart genişliği `296 dp` (`wideExpandedCard = false`), `14 dp` iç boşluk, dengeli yükseklikler (Müzik `154 dp`, Bildirim/WhatsApp `124 dp`, Şarj `90 dp`, Arama `88 dp`).
- **Tam Boyut & Yazı Özelleştirme (`Görünüm` & `Konum`):** `Dar (272 dp) | Normal (296 dp) | Tam Geniş` iOS Segmented Control, `Geniş Kart` anahtarı, `240–360 dp` genişlik sürgüsü (`−`/`+`), `Açık Kart Ölçeği` (`Küçük/Normal/Büyük`) ve `Yazı Boyutu` (`Küçük/Normal/Büyük`).
- **Sıfır Ripple & Kesintisiz Hitbox/Gölge:** Overlay üzerindeki tüm Material ripple efektleri kaldırıldı (yumuşak `0.97f` yay basılma efekti). `WindowManager` ve kök Compose alanına **`16 dp` şeffaf güvenlik boşluğu** ve layout tabanlı düşüş eklendi; kenar ve parlama efektleri görünmez sınırda asla kesilmez.
- **Sabit & Ortalanmış 5 Sekmeli OLED Alt Bar:** `Scaffold` + `innerPadding` ile kayan içerik alt barın arkasına geçmez; 5 sekme eşit `weight(1f)` ile `58 dp` opak `#0E0E10` barda milimetrik ortalanır.
- **%100 Birebir iOS Settings Arayüzü:** Kaba 2×2 bloklar ve dev önizleme kutuları kaldırıldı; `32 sp Bold` başlık, yuvarlak `🔍` arama, `14 dp` `#1C1C1E` dikey liste grupları, `28 dp` / `7 dp` köşeli ikonlar, `#0A84FF` mavi onay işareti `✓`, kayan haplı `CupertinoSegmentedControl` ve `#000000` OLED koyu zemin.
- **Sabit İmza:** `aura-release.jks` sabit imzası ve `versionCode 30100` ile `v3.0.0` üzerine sorunsuz güncellenir.

## 🆕 v3.0.0 Yenilikleri

- **4 Açılma Düzeni + Otomatik Önizleme:** `Damla` (parlak kenarlı sıvı orb), `Uydu` (yan baloncukla ayrık kart), `Split` (yan yaylarla ayrık kart) ve `Klasik` (tek hap büyüme). Düzen değiştirince ada otomatik önizlenir.
- **Çoklu Kart Geçişi:** Birden fazla etkinlik aktifken (Kayıt + Navigasyon + Arama + Müzik) açık kartı sola/sağa kaydırarak veya üstteki mini baloncuktan geçiş.
- **5 Kademeli Hacimsel El Feneri (Android 13+):** `turnOnTorchWithStrengthLevel` ile `%20 / %40 / %60 / %80 / %100` parlaklık sürükleme/dokunma kontrolü ve canlı ışık hüzmesi animasyonu.
- **Yüz Tanıma (`Hap` / `Büyük kart`):** Büyük kartta dönen **yeşil 3D tel kafes küre** → gülen yeşil Face ID geçişi; Hap modunda solda kilit + sağda yeşil tarama halkası.
- **Özel Canlı Kartlar:** Ekran Kaydı (`0:36` + kırmızı dalga formu + Duraklat/Durdur), Navigasyon (`350 m` + `Atatürk Caddesi` + `Navigasyondan çık`), Zamanlayıcı (amber `Duraklat` / `İptal` + parlayan turuncu çubuk), Şarj canlı telemetri (`24,0 W • 4,1 V • 31,5 °C`), Kafa Üstü kulaklık (`JBL Tune 570BT`, `%74`).
- **Hizalama Rehberi & Tüm Modüller (11/11):** Gerçek ekranda yeşil kamera halkası, `Kamera deliğine hizala`, `Deliksiz Ekran` profili, `Tüm Modüller (11/11)` alt sayfası ve markalı Splash logosu.

## ✨ Öne Çıkan Özellikler (v2.0+)

1. **Akıllı Çapa (Anchor-Aware) Kenar Kamera Düzeltmesi (Huawei P40 / P40 Pro / Mate 40):**
   - `DisplayCutout` konumunu otomatik sınıflandırır (`Sol Kenar`, `Sağ Kenar`, `Merkez`).
   - Sol üst kameralı telefonlarda ada kameranın soluna kilitlenir ve tüm içerik **yalnızca sağa doğru** akıcı biçimde uzar.
   - Cihaz profilleri: **Samsung Galaxy A17 5G**, **Samsung Galaxy A36 5G**, **Galaxy S21–S26**, **Huawei P40 / P40 Pro / P40 Pro+** (`LEFT_EDGE`), Mate, Pura, Xiaomi, Pixel, Honor, OnePlus ve daha fazlası.
2. **Boşta 3 Görünüm Modu:** **Hap** (görünür & dokununca esner), **Gizli** (görünmez ama dokunmatik kısayollar çalışır), **Kapalı** (tamamen pasif).
3. **5 Sekmeli Premium iOS Arayüzü + Global Arama (`🔍`):** `Ada` (15 modüllü canlı **Önizle** ızgarası + *Hepsini birlikte göster* / *Temizle*), `Konum` (`0,5 dp` `−`/`+` butonları + Geniş Kart), `Görünüm`, `Davranış`, `Modüller`.
4. **13 Hap Teması + 8 Kart Teması + "Kendi Tasarımını Yap" Stüdyosu:** `Fluid Glass`, `Aurora`, `Nabız`, `Kuyruklu yıldız`, `Prizma`, `Kıvılcım`, `Deonit Design`, `Kristal Cam`, `Siyah Obsidyen` ve özel stüdyo.
5. **Tüm Kulaklıklar ve Araç Bluetooth Desteği:** Anker Soundcore, Ugreen, Huawei FreeBuds, Samsung Galaxy Buds, Apple AirPods, Sony, JBL, Xiaomi/Redmi Buds, QCY, Baseus, Nothing Ear, Marshall + TWS, Kafa Üstü ve Araç profilleri.
6. **Uygulama İçi Otomatik Güncelleme:** Yalnızca GitHub Releases uç noktasını (`api.github.com/repos/emr9402/AuraIsland/releases/latest`) kontrol eder; sıfır kullanıcı verisi gönderir, yeni sürümü uygulama içinden indirip `FileProvider` ile kurulum ekranını açar.

---

## 🔒 Gizlilik / Privacy
- **Sıfır GMS / Firebase:** GMS'siz **Huawei EMUI / HarmonyOS** cihazlarda %100 çalışır.
- `INTERNET` izni yalnızca GitHub Releases sürüm kontrolü ve APK indirme için kullanılır; bildirimler, mesajlar ve profil fotoğrafları cihaz dışına **asla** gönderilmez.

---

## 🔋 Markaya Özel Pil Ayarları
| Marka | Önerilen Ayar |
|---|---|
| **Samsung (One UI)** | Ayarlar → Uygulamalar → AuraIsland → Pil → **Kısıtlanmamış** |
| **Huawei (EMUI / HarmonyOS)** | Ayarlar → Pil → Uygulama Başlatma → AuraIsland → **Manuel Yönet** (3 anahtarı da açın) |
| **Xiaomi (HyperOS / MIUI)** | Uygulama Bilgisi → **Otomatik Başlatma: Açık** → Pil Tasarrufu: **Kısıtlama Yok** |

---

## 🔐 Kalıcı İmzalama & GitHub Actions Secret Kurulumu (Release Signing)

Uygulama içi güncellemelerin (OTA) Samsung ve tüm Android cihazlarda **"Uygulama yüklenmedi"** hatası vermeden üstüne kurulabilmesi için yerel ve GitHub Actions derlemeleri **aynı sabit keystore** (`app/aura-release.jks`) ile `v1+v2+v3` şemasında imzalanmalıdır.

### 1. Yerel Keystore (`app/aura-release.jks` — `.gitignore` içinde tutulur)
```bash
keytool -genkeypair \
  -keystore app/aura-release.jks \
  -alias auraisland \
  -keyalg RSA -keysize 2048 -sigalg SHA256withRSA \
  -validity 10000 \
  -dname "CN=AuraIsland, OU=OpenSource, O=AuraIsland, L=Istanbul, ST=Istanbul, C=TR"
```
Proje kök dizininde `keystore.properties` (gitignored) oluşturun:
```properties
storeFile=aura-release.jks
storePassword=YOUR_STORE_PASSWORD
keyAlias=auraisland
keyPassword=YOUR_KEY_PASSWORD
```

### 2. GitHub Actions için Base64 Secret Kurulumu
Keystore dosyasını base64 formatına çevirin ve **Settings → Secrets and variables → Actions** altına (veya `gh` CLI ile) aşağıdaki 4 secret'ı ekleyin:

```bash
# Base64 çıktısını üretip doğrudan GitHub Secret olarak kaydetme (önerilen):
base64 -w 0 app/aura-release.jks | gh secret set KEYSTORE_BASE64
printf '%s' 'YOUR_STORE_PASSWORD' | gh secret set KEYSTORE_PASSWORD
printf '%s' 'auraisland' | gh secret set KEY_ALIAS
printf '%s' 'YOUR_KEY_PASSWORD' | gh secret set KEY_PASSWORD
```

| Secret Adı | Açıklama |
|---|---|
| `KEYSTORE_BASE64` | `app/aura-release.jks` dosyasının tek satır (`-w 0`) base64 çıktısı |
| `KEYSTORE_PASSWORD` | Keystore şifresi |
| `KEY_ALIAS` | Anahtar alias adı (`auraisland`) |
| `KEY_PASSWORD` | Anahtar şifresi |

> **Önemli:** GitHub Actions iş akışı (`.github/workflows/android-build.yml`), `v*` etiketli bir sürüm derlenirken `KEYSTORE_BASE64` eksikse **derlemeyi bilerek durdurur**; böylece hiçbir zaman rastgele/uyumsuz imzalı APK yayınlanmaz. Ayrıca `app/build.gradle.kts` içindeki `versionCode` formülü (`major * 10000 + minor * 100 + patch`) her sürümde kesin artışı garanti eder.

---

## 🚀 Derleme
```bash
./gradlew clean testDebugUnitTest assembleRelease
```
MIT Lisansı ile yayınlanmıştır ([LICENSE](LICENSE)).

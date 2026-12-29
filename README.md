# AuraIsland v2.1.2 🏝️

> **Türkçe | English** — Samsung, Huawei (EMUI / HarmonyOS - GMS'siz), Xiaomi ve tüm Android 9–15 cihazlar için ultra akıcı, %100 GMS'siz, **akıllı kenar kamera çapalı** (Huawei P40/P40 Pro uyumlu), 5 sekmeli iOS tasarımlı açık kaynaklı Dinamik Ada uygulaması.

[![Android](https://img.shields.io/badge/Android-9%2B%20(API%2028--35)-34C759?logo=android)](https://developer.android.com)
[![Version](https://img.shields.io/badge/Release-v2.1.2-0A84FF)](https://github.com/emr9402/AuraIsland/releases/tag/v2.1.2)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-UI-4285F4)](https://developer.android.com/jetpack/compose)
[![Zero GMS](https://img.shields.io/badge/GMS%20%2F%20Firebase-Zero-success)](#-gizlilik--privacy)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

---

## 🆕 v2.1.2 Yenilikleri (What's New)

- **Kalıcı Sabit Release İmzası & Sorunsuz Uygulama İçi Güncelleme:**
  - Yerel ve GitHub Releases APK'ları artık aynı kalıcı `aura-release.jks` (`v1+v2+v3`, `RSA 2048`) anahtarıyla imzalanır.
  - Monotonik semantik `versionCode` koruması (`major * 10000 + minor * 100 + patch`, örn. `v2.1.2` → `20102`) eklendi; her sürümde bir önceki sürümden kesinlikle yüksek olduğu Gradle derleme anında doğrulanır.
  - *Not:* Daha önceki geçici CI imzalı `v2.0.0` / `v2.1.0` GitHub Release sürümünden geçerken tek seferlik kaldırıp `v2.1.2` kurmanız gerekir; bundan sonraki tüm güncellemeler doğrudan üstüne kurulur.
- **v2.1.0 Yenilenen 6 Genişletilmiş Kart & Jestler:** Müzik (`SquigglySeekbar` + `1:45 / -2:25` + ses çıkış seçici), Kulaklık (3D kutu + 3'lü/1'li dairesel pil halkaları), WhatsApp/Telefon Arama (baş harf/PP + uygulama rozeti), Sıvı Dalgalı Şarj (`W / V / °C / mA` + tahmini dolum süresi), WhatsApp Hızlı Cevapla (`⏩ Cevapla`), kare Face ID kartı, aşağı çek/yukarı it & dışa dokunma jestleri.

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

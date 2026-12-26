# AuraIsland 🏝️

> **Türkçe | English** — Samsung, Huawei (EMUI / HarmonyOS - GMS'siz) ve tüm Android 9–15 cihazlar için ultra akıcı, düşük pil tüketimli, **%100 çevrimdışı** ve tamamen özelleştirilebilir açık kaynaklı iPhone Dinamik Ada uygulaması.

[![Android Build](https://img.shields.io/badge/Android-9%2B%20(API%2028--35)-34C759?logo=android)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-UI-4285F4)](https://developer.android.com/jetpack/compose)
[![Zero GMS](https://img.shields.io/badge/GMS%20%2F%20Firebase-Zero-success)](#gizlilik-ve-performans--privacy--performance)
[![Zero Internet](https://img.shields.io/badge/INTERNET%20Permission-None-0A84FF)](#gizlilik-ve-performans--privacy--performance)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

---

## 🇹🇷 Türkçe Rehber

### ✨ Özellikler
- **iPhone Dinamik Ada Durumları:** `Idle / Gizli`, `Compact`, `Minimal (Çoklu Aktivite Baloncuğu)` ve `Expanded / Genişletilmiş` durumları arasında 60/120Hz uyumlu fizik tabanlı yay (`SpringSpec`) animasyonları.
- **Şarj & Pil Göstergeleri:** Hızlı şarj algılama, tahmini watt bilgisi, düşük pil (%20 / %10) uyarısı ve 4 seçilebilir dolum animasyonu:
  - *Akıcı Dalga (Fluid Wave)*
  - *Neon Halka (Neon Ring)*
  - *Parıltı Parçacıkları (Sparkle Particles)*
  - *Klasik iOS Yeşil Pil (Classic iOS Battery)*
- **Tüm Arka Plan Ses Medyası:** Spotify, YouTube Music, Apple Music, tarayıcı sesleri ve podcast uygulamaları için `MediaSessionManager` desteği. Kompakt modda albüm kapağı ve albüm rengine uyumlu canlı ses dalgası; genişletildiğinde sarılabilir süre çubuğu (seekbar) ve tam oynatma kontrolleri.
- **Akıllı Bildirimler, Profil Fotoğrafları & Spot Işığı:** `NotificationListenerService` + `MessagingStyle` ile gönderen ve grup profil fotoğrafları (`128×128` küçültülmüş `LruCache`). `Notification.color` + AndroidX `Palette` ile dinamik uygulama rengi ve adanın çevresinde özelleştirilebilir **ambient spotlight glow + dönen kenarlık (stroke)**.
- **Sistem Etkinlikleri:** Sessiz / Titreşim / Zil modu geçişi, Bluetooth cihaz bağlantı & pil göstergesi, gelen/aktif arama kontrolleri ve arka planda akan yerleşik **Kronometre / Zamanlayıcı**.
- **Görsel Temalar & Cam Efektleri:**
  - **OLED Simsiyah (`#000000`)**
  - **Buğlu Cam (Frosted Glass / Glassmorphism)** — Android 12+ için gerçek `RenderEffect` ve `blurBehindRadius` bulanıklığı, Android 9–11 için optimize edilmiş yarı saydam fallback
  - **Buğusuz Şeffaf Cam (Clear Glass)**
  - **Renkli Cam (Tinted Glass)** — Özelleştirilebilir renk ve opaklık
- **Jestler & Hızlı Dock (Quick Dock):** Tek tıklama, çift tıklama, basılı tutma, sola/sağa kaydırma hareketlerine *Hızlı Dock, El Feneri, Kamera, Kronometre, Ekran Görüntüsü, Ekranı Kilitle, Sessiz Mod, Medya Oynat/Duraklat* veya *Seçilen Uygulama Başlat* atama. Hızlı Dock içine istediğiniz uygulamaları ekleyip sıralayın.
- **Cihaz Kamera Hizası Veritabanı (`device_presets.json`):** `DisplayCutout` API ile otomatik algılama + 50 hazır profil (**Samsung** S21–S26, A34–A56, Z Flip/Fold; **Huawei** P40–P60, Pura 70/80, Mate 40–70, Nova; **Xiaomi / Redmi / POCO**; **Google Pixel** 7–10; **OnePlus / Oppo / Realme / Vivo / Honor / Nothing / Motorola**) + dp hassasiyetinde manuel ince ayar.
- **Birebir iOS Settings (Cupertino) Arayüzü:** Canlı önizlemeli, açık/OLED koyu temalı, Türkçe/İngilizce destekli modern Jetpack Compose ayarlar uygulaması.

### 🛡️ Gizlilik ve Performans
- **Sıfır İnternet İzni:** `AndroidManifest.xml` içinde `android.permission.INTERNET` açıkça kaldırılmıştır (`tools:node="remove"`).
- **Sıfır GMS / Firebase:** Saf AOSP ve AndroidX API'leri — GMS'siz **Huawei EMUI / HarmonyOS** cihazlarda %100 sorunsuz çalışır.
- **Olay Güdümlü (Event-Driven):** Sabit aralıklı `Handler`/`Timer` veya `while(true)` polling döngüsü yoktur. Ekran kapandığında (`ACTION_SCREEN_OFF`) veya ada boştayken tüm animasyonlar tamamen durur.

### 🔋 Markaya Özel Pil Ayarları
| Marka | Önerilen Ayar |
|---|---|
| **Samsung (One UI)** | Ayarlar → Uygulamalar → AuraIsland → Pil → **Kısıtlanmamış** |
| **Huawei (EMUI / HarmonyOS)** | Ayarlar → Pil → Uygulama Başlatma → AuraIsland → **Manuel Yönet** (3 anahtarı da açın) |
| **Xiaomi (HyperOS / MIUI)** | Uygulama Bilgisi → **Otomatik Başlatma: Açık** → Pil Tasarrufu: **Kısıtlama Yok** |
| **OnePlus / Oppo / Realme** | Uygulama Yönetimi → Arka Plan Etkinliğine İzin Ver & Otomatik Başlatma |

### 🏗️ Modüler Mimari
```text
AuraIsland/
├── app/            # Services (Accessibility, NotificationListener, Fallback), DI, MainActivity, TR/EN
├── core/           # IslandStateEngine, AuraSettings, BitmapLruCache, ColorExtractor, OemHelper, Timer
├── presets/        # device_presets.json (50 cihaz profili), DisplayCutoutDetector
├── media/          # Event-driven MediaSessionMonitor & MediaSessionMapper
├── notifications/  # NotificationParser (MessagingStyle, avatars, calls) & ActionRegistry
├── overlay/        # IslandWindowManager, IslandSurface, ChargingAnimations, AudioVisualizer, QuickDock
└── ui-ios/         # Cupertino / iOS Settings Jetpack Compose UI & Onboarding Wizard
```

### 🚀 Kurulum ve Derleme
1. Hazır APK'yı [Releases](../../releases) sayfasından indirin (veya yerel olarak `dist/AuraIsland-v1.0.0.apk`).
2. Bilinmeyen kaynaklardan yüklemeye izin verip kurun.
3. İlk açılıştaki 3 adımlı iOS kurulum sihirbazından **Erişilebilirlik (veya Yedek Overlay)**, **Bildirim Erişimi** ve **Pil Optimizasyonu** adımlarını tamamlayın.

Kaynak koddan derlemek için:
```bash
./gradlew test
./gradlew assembleDebug
```

---

## 🇬🇧 English Guide

### ✨ Highlights
- **Fluid iPhone Dynamic Island States:** Physics-based `SpringSpec` transitions across `Idle`, `Compact`, `Minimal (Dual-Activity Bubble)`, and `Expanded` tuned for 60/120Hz displays.
- **Charging & Battery Animations:** Fast-charge detection, estimated wattage, low-battery (20% / 10%) alerts, and 4 selectable animations: *Fluid Wave*, *Neon Ring*, *Sparkle Particles*, and *Classic iOS Battery*.
- **Universal Background Media:** Works with Spotify, YouTube Music, Apple Music, browsers, and podcasts via `MediaSessionManager` with dominant-color audio visualizer and interactive seekbar.
- **Notifications, Avatars & Spotlight Glow:** `MessagingStyle` sender/group profile photos (downscaled to `128×128` in `LruCache`), brand/Palette color extraction, and customizable ambient spotlight glow + animated rotating border stroke.
- **4 Glass & OLED Themes:** OLED Black (`#000000`), Frosted Glass (`RenderEffect` / `blurBehindRadius` on Android 12+ with translucent fallback on Android 9–11), Clear Glass, and Tinted Glass.
- **Gestures & Quick Dock:** Customize single tap, double tap, long press, swipe left, and swipe right with Quick Dock, Flashlight, Camera, Stopwatch, Screenshot, Lock Screen, Ringer Mode, Media Play/Pause, or Launch Any App.
- **50+ Device Cutout Presets + Auto `DisplayCutout`:** Covers Samsung S21–S26 / A-series / Z Flip & Fold, Huawei P/Pura/Mate/Nova, Xiaomi/Redmi/POCO, Pixel 7–10, OnePlus, Oppo, Realme, Vivo, Honor, Nothing, and Motorola.
- **Zero Internet & Zero GMS:** 100% offline privacy, zero Google Play Services, works seamlessly on GMS-free Huawei EMUI / HarmonyOS devices.

### Build from Source
```bash
./gradlew test
./gradlew assembleDebug
```
The compiled debug APK is exported to `app/build/outputs/apk/debug/app-debug.apk`.

### 📄 License
Released under the [MIT License](LICENSE).

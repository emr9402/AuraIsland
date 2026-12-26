# AuraIsland v2.0.0 🏝️

> **Türkçe | English** — Samsung, Huawei (EMUI / HarmonyOS - GMS'siz), Xiaomi ve tüm Android 9–15 cihazlar için ultra akıcı, %100 GMS'siz, **akıllı kenar kamera çapalı** (Huawei P40/P40 Pro uyumlu), 5 sekmeli iOS tasarımlı açık kaynaklı Dinamik Ada uygulaması.

[![Android](https://img.shields.io/badge/Android-9%2B%20(API%2028--35)-34C759?logo=android)](https://developer.android.com)
[![Version](https://img.shields.io/badge/Release-v2.0.0-0A84FF)](https://github.com/emr9402/AuraIsland/releases/tag/v2.0.0)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-UI-4285F4)](https://developer.android.com/jetpack/compose)
[![Zero GMS](https://img.shields.io/badge/GMS%20%2F%20Firebase-Zero-success)](#-gizlilik--privacy)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

---

## 🆕 v2.0.0 Yenilikleri (What's New)

1. **Akıllı Çapa (Anchor-Aware) Kenar Kamera Düzeltmesi (Huawei P40 / P40 Pro / Mate 40):**
   - `DisplayCutout` konumunu otomatik sınıflandırır (`Sol Kenar`, `Sağ Kenar`, `Merkez`).
   - Sol üst kameralı telefonlarda ada kameranın soluna kilitlenir ve tüm içerik **yalnızca sağa doğru** akıcı biçimde uzar.
   - Yeni cihaz profilleri: **Samsung Galaxy A17 5G**, **Samsung Galaxy A36 5G**, **Huawei P40 / P40 Pro / P40 Pro+** (`LEFT_EDGE`).
2. **Boşta 3 Görünüm Modu:** **Hap** (görünür & dokununca esner), **Gizli** (görünmez ama dokunmatik kısayollar çalışır), **Kapalı** (tamamen pasif).
3. **5 Sekmeli Premium iOS Arayüzü + Global Arama (`🔍`):** `Ada` (15 modüllü canlı **Önizle** ızgarası), `Konum` (`0,5 dp` `−`/`+` butonları + Geniş Kart), `Görünüm`, `Davranış`, `Modüller`.
4. **13 Hap Teması + 8 Kart Teması + "Kendi Tasarımını Yap" Stüdyosu:**
   - **Animatif Temalar:** `Fluid Glass`, `Aurora`, `Nabız`, `Kuyruklu yıldız`, `Prizma`, `Kıvılcım` (*Hareketi azalt* açıksa sabit kalır).
   - **Klasik Temalar:** `Siyah`, `Cam kenar`, `İnce çizgi`, `Modül rengi`, `Neon`, `Grafit`, `Gece`.
   - **Kart İçi Temalar:** `Temaya uygun`, `Saf siyah`, `Modül rengi`, `Siyah Obsidyen`, `Koyu Saydam Cam`, `Kristal Cam`, `Deonit Design` (opaklık + üst ışık çizgisi), `Özel Tasarım`.
   - **Canlı Stüdyo:** 3 duvar kağıdı üzerinde **dalgalı (squiggly) seekbar**, müzik durunca çekilip çalınca yükselen **albüm ışıması**, **1px cam kenar parlaklığı**, *Adada Dene* ve *Kaydet*.
5. **Tüm Kulaklıklar ve Araç Bluetooth Desteği:** Anker Soundcore, Ugreen, Huawei FreeBuds, Samsung Galaxy Buds, Apple AirPods, Sony, JBL, Xiaomi/Redmi Buds, QCY, Baseus, Nothing Ear, Marshall + TWS, Kafa Üstü ve Araç profilleri; animasyonlu bağlantı halkası, `getBatteryLevel`, metadata (Sol/Sağ/Kılıf) ve GATT `0x180F` pil okuma.
6. **Davranış & Modüller İyileştirmeleri:** Otomatik küçülme (`Kapalı/4/6/10 sn`), bildirim paneli & **Now Bar / HyperIsland** çakışma gizleme, kilit ekranı Face ID animasyonu, deneysel **Ada İçinde Hızlı Yanıt (`RemoteInput`)**, duraklatınca 15 sn sonra gizlenme, canlı **Watt / Voltaj / Sıcaklık** şarj detayı ve uygulama bazlı bildirim filtresi.
7. **Uygulama İçi Otomatik Güncelleme:** Yalnızca GitHub Releases uç noktasını (`api.github.com/repos/emr9402/AuraIsland/releases/latest`) kontrol eder; sıfır kullanıcı verisi gönderir, yeni sürümü uygulama içinden indirip `FileProvider` ile kurulum ekranını açar.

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

## 🚀 Derleme
```bash
./gradlew clean testDebugUnitTest assembleDebug
```
MIT Lisansı ile yayınlanmıştır ([LICENSE](LICENSE)).

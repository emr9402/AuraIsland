package com.auraisland.core.bluetooth

import com.auraisland.core.model.BluetoothDeviceCategory
import com.auraisland.core.model.HeadphoneBrand

data class ClassifiedBluetoothDevice(
    val brand: HeadphoneBrand,
    val category: BluetoothDeviceCategory,
    val displayBrand: String
)

/**
 * Recognizes popular TWS earbuds, over-ear headphones, and car audio systems by name
 * and Bluetooth device class (pure Kotlin, 100% JVM unit testable).
 */
object BluetoothAccessoryCatalog {

    // Android BluetoothClass.Device constants duplicated so this class stays pure JVM testable
    const val DEVICE_CLASS_AUDIO_VIDEO_CAR_AUDIO = 0x0420
    const val DEVICE_CLASS_AUDIO_VIDEO_HEADPHONES = 0x0418
    const val DEVICE_CLASS_AUDIO_VIDEO_WEARABLE_HEADSET = 0x0404
    const val DEVICE_CLASS_AUDIO_VIDEO_LOUDSPEAKER = 0x0414
    const val DEVICE_CLASS_AUDIO_VIDEO_PORTABLE_AUDIO = 0x041C
    const val DEVICE_CLASS_AUDIO_VIDEO_HIFI_AUDIO = 0x0428

    fun classify(deviceName: String?, deviceClass: Int = 0): ClassifiedBluetoothDevice {
        val raw = deviceName?.trim().orEmpty()
        val lower = raw.lowercase()

        val brand = when {
            lower.contains("soundcore") || lower.contains("liberty") ||
                lower.contains("space q") || lower.contains("space a") ||
                lower.contains("space one") || lower.contains("life q") ||
                lower.contains("life p") || lower.contains("life note") ||
                lower.contains("anker") || lower.contains("r50i") ||
                lower.contains("p20i") || lower.contains("p30i") ||
                lower.contains("p40i") || lower.contains("q20i") ||
                lower.contains("q30") || lower.contains("q45") -> HeadphoneBrand.ANKER_SOUNDCORE

            lower.contains("ugreen") || lower.contains("hitune") -> HeadphoneBrand.UGREEN

            lower.contains("freebuds") || lower.contains("freeclip") ||
                lower.contains("freelace") || lower.contains("huawei") -> HeadphoneBrand.HUAWEI_FREEBUDS

            lower.contains("qcy") || lower.contains("ht05") ||
                lower.contains("ht07") || lower.contains("melobuds") -> HeadphoneBrand.QCY

            lower.contains("baseus") || lower.contains("bowie") ||
                lower.contains("wm01") || lower.contains("wm02") -> HeadphoneBrand.BASEUS

            lower.contains("nothing ear") || lower.contains("ear (") ||
                lower.contains("ear(1)") || lower.contains("ear(2)") ||
                lower.contains("cmf buds") -> HeadphoneBrand.NOTHING_EAR

            lower.contains("marshall") || lower.contains("major ") ||
                lower.contains("monitor ") || lower.contains("motif ") -> HeadphoneBrand.MARSHALL

            lower.contains("redmi buds") || lower.contains("xiaomi buds") ||
                lower.contains("airdots") || lower.contains("poco pods") ||
                lower.contains("mi true") -> HeadphoneBrand.XIAOMI_REDMI

            lower.contains("jbl") || lower.contains("tune ") ||
                lower.contains("live ") || lower.contains("tour ") ||
                lower.contains("wave ") || lower.contains("quantum") -> HeadphoneBrand.JBL

            lower.contains("galaxy buds") || lower.contains("buds2") ||
                lower.contains("buds 2") || lower.contains("buds3") ||
                lower.contains("buds 3") || lower.contains("buds fe") ||
                lower.contains("buds pro") || lower.contains("buds live") ||
                lower.contains("buds+") || lower.contains("sm-r") -> HeadphoneBrand.SAMSUNG_BUDS

            lower.contains("airpods") || lower.contains("beats") ||
                lower.contains("powerbeats") -> HeadphoneBrand.APPLE_AIRPODS

            lower.contains("wh-1000") || lower.contains("wh-ch") ||
                lower.contains("wf-1000") || lower.contains("wf-c") ||
                lower.contains("linkbuds") || lower.contains("sony") ||
                lower.contains("xm4") || lower.contains("xm5") -> HeadphoneBrand.SONY

            else -> HeadphoneBrand.GENERIC
        }

        val category = when {
            isCarAudio(lower, deviceClass) -> BluetoothDeviceCategory.CAR_AUDIO
            isOverEar(lower, deviceClass) -> BluetoothDeviceCategory.OVER_EAR_HEADPHONES
            isSpeaker(lower, deviceClass) -> BluetoothDeviceCategory.SPEAKER
            brand != HeadphoneBrand.GENERIC ||
                lower.contains("buds") || lower.contains("pods") ||
                lower.contains("tws") || lower.contains("ear") ||
                deviceClass == DEVICE_CLASS_AUDIO_VIDEO_WEARABLE_HEADSET -> BluetoothDeviceCategory.TWS_EARBUDS
            else -> BluetoothDeviceCategory.GENERIC
        }

        val label = when {
            category == BluetoothDeviceCategory.CAR_AUDIO -> "Araç Sistemi"
            brand != HeadphoneBrand.GENERIC -> brand.displayName
            category == BluetoothDeviceCategory.OVER_EAR_HEADPHONES -> "Kafa Üstü Kulaklık"
            category == BluetoothDeviceCategory.TWS_EARBUDS -> "TWS Kulaklık"
            category == BluetoothDeviceCategory.SPEAKER -> "Hoparlör"
            else -> "Bluetooth"
        }

        return ClassifiedBluetoothDevice(brand = brand, category = category, displayBrand = label)
    }

    private fun isCarAudio(lower: String, deviceClass: Int): Boolean {
        if (deviceClass == DEVICE_CLASS_AUDIO_VIDEO_CAR_AUDIO) return true
        val carKeywords = listOf(
            "car", "auto", "bmw", "mercedes", "audi", "volkswagen", "vw ", "ford", "sync",
            "toyota", "honda", "renault", "fiat", "hyundai", "kia", "peugeot", "opel",
            "skoda", "seat", "dacia", "volvo", "nissan", "mazda", "carplay", "uconnect",
            "mbux", "myford", "chevrolet", "tesla", "togg", "byd", "chery", "mg "
        )
        return carKeywords.any { lower.contains(it) }
    }

    private fun isOverEar(lower: String, deviceClass: Int): Boolean {
        if (deviceClass == DEVICE_CLASS_AUDIO_VIDEO_HEADPHONES) return true
        val overEarKeywords = listOf(
            "max", "wh-", "space q", "space one", "life q", "q20", "q30", "q35", "q45",
            "major", "monitor", "hd ", "studio", "momentum", "bose qc", "quietcomfort",
            "crusher", "over-ear", "headphone", "tour one", "live 6", "live 7", "tune 7",
            "h3", "h4", "h5", "h6", "choice", "max5"
        )
        return overEarKeywords.any { lower.contains(it) }
    }

    private fun isSpeaker(lower: String, deviceClass: Int): Boolean {
        if (deviceClass == DEVICE_CLASS_AUDIO_VIDEO_LOUDSPEAKER ||
            deviceClass == DEVICE_CLASS_AUDIO_VIDEO_PORTABLE_AUDIO ||
            deviceClass == DEVICE_CLASS_AUDIO_VIDEO_HIFI_AUDIO
        ) {
            return true
        }
        return lower.contains("speaker") || lower.contains("charge ") ||
            lower.contains("flip ") || lower.contains("boombox") ||
            lower.contains("soundlink") || lower.contains("megaboom") ||
            lower.contains("go 3") || lower.contains("go 4")
    }
}

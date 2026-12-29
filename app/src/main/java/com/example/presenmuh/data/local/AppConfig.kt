package com.example.presenmuh.data.local

import com.example.presenmuh.BuildConfig

/**
 * Central build-injected configuration values backed by gradle.properties / local.properties.
 */
object AppConfig {
    val defaultBaseUrl: String = BuildConfig.BASE_URL
    val emulatorBaseUrl: String = BuildConfig.EMULATOR_BASE_URL
    val usbBaseUrl: String = BuildConfig.USB_BASE_URL

    val httpConnectTimeoutSeconds: Long = BuildConfig.HTTP_CONNECT_TIMEOUT_SECONDS
    val httpReadTimeoutSeconds: Long = BuildConfig.HTTP_READ_TIMEOUT_SECONDS
    val httpWriteTimeoutSeconds: Long = BuildConfig.HTTP_WRITE_TIMEOUT_SECONDS

    val defaultTarifInstruktur: Long = BuildConfig.DEFAULT_TARIF_INSTRUKTUR
    val defaultTarifAsisten: Long = BuildConfig.DEFAULT_TARIF_ASISTEN
}

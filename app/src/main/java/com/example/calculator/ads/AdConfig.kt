package com.example.calculator.ads

import com.example.BuildConfig

object AdConfig {
    const val ADMOB_APP_ID = "ca-app-pub-4541047981802203~1921719504"

    private const val PROD_BANNER_AD_UNIT_ID = "ca-app-pub-4541047981802203/1525445326"
    private const val PROD_INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-4541047981802203/6394628629"

    // Google official test ad units used automatically in debug builds to protect your AdMob account
    private const val TEST_BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"
    private const val TEST_INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"

    val bannerAdUnitId: String
        get() = if (BuildConfig.DEBUG) TEST_BANNER_AD_UNIT_ID else PROD_BANNER_AD_UNIT_ID

    val interstitialAdUnitId: String
        get() = if (BuildConfig.DEBUG) TEST_INTERSTITIAL_AD_UNIT_ID else PROD_INTERSTITIAL_AD_UNIT_ID

    // Frequency capping to keep the app smooth and policy-compliant
    const val MIN_INTERSTITIAL_INTERVAL_MS = 120_000L
    const val TRANSITIONS_BEFORE_INTERSTITIAL = 4
}

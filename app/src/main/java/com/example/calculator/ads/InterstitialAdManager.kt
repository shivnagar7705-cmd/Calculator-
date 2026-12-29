package com.example.calculator.ads

import android.app.Activity
import android.content.Context
import android.os.SystemClock
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

class InterstitialAdManager(context: Context) {

    private val appContext: Context = context.applicationContext
    private var interstitialAd: InterstitialAd? = null
    private var isLoading: Boolean = false
    private var isShowing: Boolean = false
    private var lastShownTimeMs: Long = 0L
    private var transitionCount: Int = 0

    fun loadAd() {
        if (isLoading || interstitialAd != null) return
        isLoading = true
        try {
            val adRequest = AdRequest.Builder().build()
            InterstitialAd.load(
                appContext,
                AdConfig.interstitialAdUnitId,
                adRequest,
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        interstitialAd = ad
                        isLoading = false
                    }

                    override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                        interstitialAd = null
                        isLoading = false
                        Log.d(TAG, "Interstitial failed to load: ${loadAdError.message}")
                    }
                }
            )
        } catch (e: Exception) {
            interstitialAd = null
            isLoading = false
            Log.w(TAG, "Unable to load interstitial ad", e)
        }
    }

    /**
     * Records a natural screen transition and shows an interstitial only when
     * loaded, not recently displayed, and after enough user transitions.
     * Always invokes [onComplete] so navigation never gets blocked.
     */
    fun onScreenTransition(activity: Activity?, onComplete: () -> Unit) {
        transitionCount++
        val now = SystemClock.elapsedRealtime()
        val cooldownPassed = lastShownTimeMs == 0L ||
            (now - lastShownTimeMs) >= AdConfig.MIN_INTERSTITIAL_INTERVAL_MS

        val shouldShow = activity != null &&
            !activity.isFinishing &&
            !activity.isDestroyed &&
            !isShowing &&
            interstitialAd != null &&
            cooldownPassed &&
            transitionCount >= AdConfig.TRANSITIONS_BEFORE_INTERSTITIAL

        if (!shouldShow) {
            if (interstitialAd == null && !isLoading) {
                loadAd()
            }
            onComplete()
            return
        }

        val ad = interstitialAd ?: run {
            onComplete()
            return
        }

        transitionCount = 0
        isShowing = true
        interstitialAd = null

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                isShowing = false
                lastShownTimeMs = SystemClock.elapsedRealtime()
                loadAd()
                onComplete()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                isShowing = false
                loadAd()
                onComplete()
            }

            override fun onAdShowedFullScreenContent() {
                lastShownTimeMs = SystemClock.elapsedRealtime()
            }
        }

        try {
            ad.show(activity)
        } catch (e: Exception) {
            isShowing = false
            Log.w(TAG, "Unable to show interstitial ad", e)
            loadAd()
            onComplete()
        }
    }

    fun release() {
        interstitialAd?.fullScreenContentCallback = null
        interstitialAd = null
    }

    companion object {
        private const val TAG = "InterstitialAdManager"
    }
}

package com.example.core

import android.app.Activity
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import com.example.AppConfig
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Online-only AdMob manager using Google's official TEST ad unit IDs with a 60s interstitial cooldown.
 * Initializes MobileAds off the main thread to avoid UI jank and skips WebView-backed AdMob startup
 * on emulators where System WebView logs missing variations seed signatures.
 */
object AdManager {
    private val initialized = AtomicBoolean(false)
    private val sdkReady = AtomicBoolean(false)
    private val _isSdkReady = MutableStateFlow(false)
    val isSdkReady: StateFlow<Boolean> = _isSdkReady.asStateFlow()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mainHandler = Handler(Looper.getMainLooper())

    private var interstitialAd: InterstitialAd? = null
    private var isLoading = false
    private var lastShownElapsedMs = -AppConfig.INTERSTITIAL_COOLDOWN_MS

    val isEmulator: Boolean by lazy {
        Build.FINGERPRINT.startsWith("generic") ||
            Build.FINGERPRINT.startsWith("unknown") ||
            Build.MODEL.contains("google_sdk") ||
            Build.MODEL.contains("Emulator") ||
            Build.MODEL.contains("Android SDK built for x86") ||
            Build.MANUFACTURER.contains("Genymotion") ||
            Build.HARDWARE.contains("goldfish") ||
            Build.HARDWARE.contains("ranchu") ||
            Build.PRODUCT.contains("sdk_gphone") ||
            Build.PRODUCT.contains("emulator") ||
            (Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic"))
    }

    fun ensureInitialized(context: Context, isOnline: Boolean) {
        if (!isOnline || isEmulator) return
        val appCtx = context.applicationContext
        if (initialized.compareAndSet(false, true)) {
            scope.launch {
                runCatching {
                    MobileAds.initialize(appCtx) {
                        sdkReady.set(true)
                        _isSdkReady.value = true
                        mainHandler.post { preloadInterstitial(appCtx) }
                    }
                }.onFailure {
                    initialized.set(false)
                }
            }
        } else if (sdkReady.get()) {
            mainHandler.post { preloadInterstitial(appCtx) }
        }
    }

    fun preloadInterstitial(context: Context) {
        if (isEmulator || !sdkReady.get() || interstitialAd != null || isLoading) return
        isLoading = true
        runCatching {
            InterstitialAd.load(
                context.applicationContext,
                AppConfig.ADMOB_INTERSTITIAL_UNIT_ID,
                AdRequest.Builder().build(),
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        interstitialAd = ad
                        isLoading = false
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        interstitialAd = null
                        isLoading = false
                    }
                }
            )
        }.onFailure { isLoading = false }
    }

    fun showInterstitialThen(activity: Activity?, isOnline: Boolean, onProceed: () -> Unit) {
        val ad = interstitialAd
        val now = SystemClock.elapsedRealtime()
        val cooldownPassed = (now - lastShownElapsedMs) >= AppConfig.INTERSTITIAL_COOLDOWN_MS

        if (!isOnline || activity == null || ad == null || !cooldownPassed) {
            if (isOnline && activity != null && ad == null && sdkReady.get()) {
                preloadInterstitial(activity)
            }
            onProceed()
            return
        }

        val appCtx = activity.applicationContext
        lastShownElapsedMs = now
        interstitialAd = null
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                preloadInterstitial(appCtx)
                onProceed()
            }

            override fun onAdFailedToShowFullScreenContent(error: com.google.android.gms.ads.AdError) {
                preloadInterstitial(appCtx)
                onProceed()
            }
        }
        runCatching { ad.show(activity) }.onFailure { onProceed() }
    }
}

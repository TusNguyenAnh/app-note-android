package com.example.myflynote.ui.home

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.UiComposable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.myflynote.BuildConfig
import com.example.myflynote.R
import com.example.myflynote.data.AdConsentManager
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError

private const val TAG = "HomeAdBanner"

@Composable
@UiComposable
@Suppress("COMPOSE_APPLIER_CALL_MISMATCH")
internal fun HomeAdBanner(modifier: Modifier = Modifier) {
    if (LocalInspectionMode.current) { // gia lap adbanner khi mo che do preview
        HomeAdBannerPreview(modifier = modifier)
        return
    }

    val canRequestAds by AdConsentManager.canRequestAds.collectAsStateWithLifecycle()
    if (!canRequestAds) return // neu chua cho phep se ko tai adbanner

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val screenWidthDp = LocalConfiguration.current.screenWidthDp //lay chieu rong man hinh
    var hasFailed by remember(screenWidthDp) { mutableStateOf(false) }

    val adView =
        remember(context, screenWidthDp) { //khi xoay man chieu rong thay doi thi tao lai adVỉew
            val adSize =
                AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize( // tu tinh chieu cao toi uu cho tung thiet bi
                    context,
                    screenWidthDp
                )
            AdView(context).apply {
                adUnitId = BuildConfig.ADMOB_BANNER_AD_UNIT_ID
                setAdSize(adSize)
                adListener = object : AdListener() {
                    override fun onAdLoaded() {
                        hasFailed = false
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        Log.w(TAG, "Banner failed to load (${error.code}): ${error.message}")
                        hasFailed = true
                    }
                }
                loadAd(AdRequest.Builder().build())
            }
        }

    DisposableEffect(lifecycleOwner, adView) { //Quản lý vòng đời AdView tránh rò rỉ bộ nhớ
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> adView.resume()
                Lifecycle.Event.ON_PAUSE -> adView.pause()//dừng animation/tự làm mới quảng cáo, tiết kiệm pin/mạng khi app xuong nen
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { //gỡ observer và gọi adView.destroy() khi HomeAdBanner bị gỡ khỏi màn hình hoặc tạo lại lúc xoay máy
            lifecycleOwner.lifecycle.removeObserver(observer)
            adView.destroy()
        }
    }

    if (hasFailed) return

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        color = MaterialTheme.colorScheme.background
    ) {
        AndroidView(
            factory = { adView },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
        )
    }
}

@Composable
private fun HomeAdBannerPreview(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.app_open_ad_label),
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

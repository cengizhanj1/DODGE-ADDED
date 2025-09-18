package com.cengizhan.colordodge

import android.os.Bundle
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.ads.*
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardItem
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

class MainActivity : AppCompatActivity() {
    private lateinit var gameView: GameView
    private lateinit var adView: AdView
    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        MobileAds.initialize(this)

        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )

        adView = findViewById(R.id.bannerAdView)
        val adRequest = AdRequest.Builder().build()
        adView.loadAd(adRequest)

        loadInterstitialAd()
        loadRewardedAd()

        gameView = GameView(this) {
            runOnUiThread {
                val builder = androidx.appcompat.app.AlertDialog.Builder(this)
                builder.setTitle("Oyun Bitti")
                builder.setMessage("Devam etmek için reklam izlemek ister misin?")
                builder.setPositiveButton("Evet") { _, _ ->
                    showRewardedOrInterstitial()
                }
                builder.setNegativeButton("Hayır") { _, _ ->
                    gameView.restartGame()
                }
                builder.setCancelable(false)
                builder.show()
            }
        }


        val layout = findViewById<FrameLayout>(android.R.id.content)
        layout.addView(gameView, 0)
    }

    private fun loadInterstitialAd() {
        val adRequest = AdRequest.Builder().build()
        InterstitialAd.load(
            this,
            "ca-app-pub-3461989087393755/3311802819",
            adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                    interstitialAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
                        override fun onAdDismissedFullScreenContent() {
                            interstitialAd = null
                            gameView.restartGame()
                        }

                        override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                            gameView.restartGame()
                        }

                        override fun onAdShowedFullScreenContent() {
                            interstitialAd = null
                        }
                    }
                }

                override fun onAdFailedToLoad(adError: LoadAdError) {
                    interstitialAd = null
                }
            }
        )
    }

    private fun loadRewardedAd() {
        val adRequest = AdRequest.Builder().build()
        RewardedAd.load(
            this,
            "ca-app-pub-3461989087393755/1126307387",
            adRequest,
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                }

                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    rewardedAd = null
                }
            })
    }

    override fun onPause() {
        super.onPause()
        gameView.pauseGame()
        adView.pause()
    }

    override fun onResume() {
        super.onResume()
        gameView.resumeGame()
        adView.resume()
    }

    override fun onDestroy() {
        adView.destroy()
        super.onDestroy()
    }
    private fun showRewardedOrInterstitial() {
        if (rewardedAd != null) {
            rewardedAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    loadRewardedAd()
                    gameView.restartGame()
                }

                override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                    loadRewardedAd()
                    gameView.restartGame()
                }

                override fun onAdShowedFullScreenContent() {
                    rewardedAd = null
                }
            }

            rewardedAd?.show(this) {
                // Kullanıcı reklamı izledi
                gameView.restartGame()
            }
        } else if (interstitialAd != null) {
            interstitialAd?.show(this)
            loadInterstitialAd()
        } else {
            gameView.restartGame()
        }
    }

}

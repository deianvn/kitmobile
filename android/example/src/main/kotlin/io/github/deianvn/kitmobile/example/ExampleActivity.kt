package io.github.deianvn.kitmobile.example

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import io.github.deianvn.kitmobile.KitMobile

class ExampleActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val status = TextView(this).apply { text = "KitMobile · Phase 1" }
        val interstitial = Button(this).apply {
            text = "Request interstitial"
            setOnClickListener {
                KitMobile.ads.showInterstitial { status.text = "Interstitial · ${it.name}" }
            }
        }
        val rewarded = Button(this).apply {
            text = "Request rewarded ad"
            setOnClickListener {
                KitMobile.ads.showRewarded { status.text = "Rewarded ad · ${it.result.name}" }
            }
        }
        val privacy = Button(this).apply {
            text = "Open privacy options"
            setOnClickListener {
                KitMobile.privacy.showOptions { status.text = "Privacy options · ${it.name}" }
            }
        }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val padding = (24 * resources.displayMetrics.density).toInt()
            setPadding(padding, padding, padding, padding)
            setOnApplyWindowInsetsListener { view, insets ->
                @Suppress("DEPRECATION")
                view.setPadding(
                    padding + insets.systemWindowInsetLeft,
                    padding + insets.systemWindowInsetTop,
                    padding + insets.systemWindowInsetRight,
                    padding + insets.systemWindowInsetBottom,
                )
                insets
            }
            addView(status)
            addView(interstitial)
            addView(rewarded)
            addView(privacy)
        })
    }
}

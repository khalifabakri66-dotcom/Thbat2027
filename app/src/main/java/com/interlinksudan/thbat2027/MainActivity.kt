package com.interlinksudan.thbat2027

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableIntStateOf
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.interlinksudan.thbat2027.notifications.PrayerAlerts

class MainActivity : ComponentActivity() {
    private val adhanScreenRequest = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (intent?.getBooleanExtra(EXTRA_OPEN_ADHAN_SCREEN, false) == true) {
            if (Build.VERSION.SDK_INT >= 27) {
                setShowWhenLocked(true)
                setTurnScreenOn(true)
            }
            adhanScreenRequest.intValue++
        }
        setContent { ThbatApp(adhanScreenRequest.intValue) }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra(EXTRA_OPEN_ADHAN_SCREEN, false)) {
            if (Build.VERSION.SDK_INT >= 27) {
                setShowWhenLocked(true)
                setTurnScreenOn(true)
            }
            adhanScreenRequest.intValue++
        }
    }

    override fun onResume() {
        super.onResume()
        PrayerAlerts.configure(this, PrayerAlerts.selectedCity(this))
    }

    companion object {
        const val EXTRA_OPEN_ADHAN_SCREEN = "com.interlinksudan.thbat2027.OPEN_ADHAN_SCREEN"
    }
}

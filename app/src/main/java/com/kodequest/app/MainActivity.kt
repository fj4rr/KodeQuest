package com.kodequest.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.kodequest.app.platform.AndroidAudio
import com.kodequest.app.platform.DataStoreProgressStore
import com.kodequest.app.ui.KodeQuestApp

class MainActivity : ComponentActivity() {
    private val audio = AndroidAudio()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        val store = DataStoreProgressStore(applicationContext)
        setContent { KodeQuestApp(store, audio) }
    }

    override fun onPause() {
        super.onPause()
        audio.pause()
    }

    override fun onResume() {
        super.onResume()
        audio.resume()
    }
}

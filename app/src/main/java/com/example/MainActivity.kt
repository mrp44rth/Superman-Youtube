package com.example

import android.Manifest
import android.app.PendingIntent
import android.app.PictureInPictureParams
import android.app.RemoteAction
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Bundle
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.content.ContextCompat
import com.example.service.BackgroundAudioService
import com.example.ui.YouTubeBrowserScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    companion object {
        const val ACTION_PIP_PLAY_PAUSE = "com.example.ACTION_PIP_PLAY_PAUSE"
    }

    private var isInPiP by mutableStateOf(false)
    private var isVideoPlaying by mutableStateOf(false)
    private var lastReportedPipIsPlaying: Boolean? = null
    private var togglePlayPauseHandler: (() -> Unit)? = null

    private val pipReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == ACTION_PIP_PLAY_PAUSE) {
                togglePlayPauseHandler?.invoke()
                isVideoPlaying = !isVideoPlaying
                lastReportedPipIsPlaying = null
                updatePipParams(isVideoPlaying)
            }
        }
    }

    private val screenStateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == Intent.ACTION_SCREEN_OFF) {
                // Device screen locked or turned off - keep audio playing and maintain CPU wake lock
                if (isVideoPlaying) {
                    BackgroundAudioService.start(this@MainActivity)
                }
            }
        }
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ ->
        // Permission result handled
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Register PiP action receiver
        val filter = IntentFilter(ACTION_PIP_PLAY_PAUSE)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.registerReceiver(
                this,
                pipReceiver,
                filter,
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            registerReceiver(pipReceiver, filter)
        }

        // Register Screen Off listener to guarantee audio continuity on lock screen
        val screenFilter = IntentFilter(Intent.ACTION_SCREEN_OFF)
        registerReceiver(screenStateReceiver, screenFilter)

        // Request notification permission for background playback controls on Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        // Initial PiP params
        updatePipParams(false)

        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.Black
                ) {
                    YouTubeBrowserScreen(
                        modifier = Modifier.fillMaxSize(),
                        initialUrl = "https://www.youtube.com",
                        isInPiP = isInPiP,
                        onEnterPiP = { enterPipMode() },
                        onPlayStateChanged = { playing ->
                            isVideoPlaying = playing
                            if (playing) {
                                // Start foreground service immediately when playback starts
                                BackgroundAudioService.start(this@MainActivity)
                            }
                            updatePipParams(playing)
                        },
                        onRegisterTogglePlayPause = { handler ->
                            togglePlayPauseHandler = handler
                        }
                    )
                }
            }
        }
    }

    private fun buildPipParams(isPlaying: Boolean): PictureInPictureParams? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return null

        val iconRes = if (isPlaying) {
            android.R.drawable.ic_media_pause
        } else {
            android.R.drawable.ic_media_play
        }
        val title = if (isPlaying) "Pause" else "Play"
        val intent = Intent(ACTION_PIP_PLAY_PAUSE).setPackage(packageName)
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        val pendingIntent = PendingIntent.getBroadcast(this, 100, intent, flags)
        val action = RemoteAction(
            Icon.createWithResource(this, iconRes),
            title,
            title,
            pendingIntent
        )

        val builder = PictureInPictureParams.Builder()
            .setAspectRatio(Rational(16, 9))
            .setActions(listOf(action))

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            builder.setAutoEnterEnabled(isPlaying)
            builder.setSeamlessResizeEnabled(true)
        }

        return builder.build()
    }

    private fun updatePipParams(isPlaying: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (lastReportedPipIsPlaying == isPlaying) return
            lastReportedPipIsPlaying = isPlaying
            buildPipParams(isPlaying)?.let { params ->
                try {
                    setPictureInPictureParams(params)
                } catch (_: Exception) {
                }
            }
        }
    }

    private fun enterPipMode() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            lastReportedPipIsPlaying = null
            buildPipParams(isVideoPlaying)?.let { params ->
                try {
                    enterPictureInPictureMode(params)
                } catch (_: Exception) {
                    @Suppress("DEPRECATION")
                    enterPictureInPictureMode()
                }
            }
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (isVideoPlaying && !isInPictureInPictureMode) {
                enterPipMode()
                BackgroundAudioService.start(this)
                return
            }
        }
        if (isVideoPlaying) {
            BackgroundAudioService.start(this)
        }
    }

    override fun onPause() {
        super.onPause()
        // Ensure wake lock is maintained when leaving screen or entering sleep
        if (isVideoPlaying) {
            BackgroundAudioService.start(this)
        }
    }

    override fun onStop() {
        super.onStop()
        // Ensure background audio remains uninterrupted when phone is locked or app minimized
        if (isVideoPlaying) {
            BackgroundAudioService.start(this)
        }
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        isInPiP = isInPictureInPictureMode
        // Keep foreground service and wake lock active during PiP to prevent audio starvation
        if (isVideoPlaying) {
            BackgroundAudioService.start(this)
        }
        lastReportedPipIsPlaying = null
        updatePipParams(isVideoPlaying)
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            unregisterReceiver(pipReceiver)
        } catch (_: Exception) {
        }
        try {
            unregisterReceiver(screenStateReceiver)
        } catch (_: Exception) {
        }
        if (isFinishing) {
            BackgroundAudioService.stop(this)
        }
    }
}

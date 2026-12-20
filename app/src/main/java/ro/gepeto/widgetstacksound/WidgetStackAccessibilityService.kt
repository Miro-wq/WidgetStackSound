
package ro.gepeto.widgetstacksound

import android.accessibilityservice.AccessibilityService
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Handler
import android.os.HandlerThread
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class WidgetStackAccessibilityService : AccessibilityService() {

    companion object {
        private const val PREFS_NAME = "audio_settings"
        private const val KEY_STACK_VOLUME = "stack_volume"
        private const val KEY_SCREEN_VOLUME = "screen_volume"
        private const val DEFAULT_VOLUME = 0.08f
    }

    private var soundPool: SoundPool? = null

    // Widget Stack sound
    private var clickSoundId: Int = 0

    @Volatile
    private var soundLoaded = false

    // Home <-> Apps Screen sound
    private var screenSoundId: Int = 0

    @Volatile
    private var screenSoundLoaded = false

    // Dedicated worker for screen detection
    private var screenWorker: HandlerThread? = null
    private var screenHandler: Handler? = null

    // Accessed only by the screen worker
    private var lastVisibleScreen: String? = null

    private val screenCheckRunnable = Runnable {
        checkScreenTransition()
    }

    private fun getStackVolume(): Float {
        return getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            .getFloat(KEY_STACK_VOLUME, DEFAULT_VOLUME)
            .coerceIn(0.0f, 1.0f)
    }

    private fun getScreenVolume(): Float {
        return getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            .getFloat(KEY_SCREEN_VOLUME, DEFAULT_VOLUME)
            .coerceIn(0.0f, 1.0f)
    }

    override fun onServiceConnected() {
        super.onServiceConnected()

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(1)
            .setAudioAttributes(audioAttributes)
            .build()

        soundPool?.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) {
                when (sampleId) {
                    clickSoundId -> {
                        soundLoaded = true
                        Log.i("WidgetStackDiag", "WIDGET_AUDIO_READY")
                    }

                    screenSoundId -> {
                        screenSoundLoaded = true
                        Log.i("WidgetStackDiag", "SCREEN_AUDIO_READY")
                    }
                }
            } else {
                Log.e(
                    "WidgetStackDiag",
                    "AUDIO_LOAD_FAILED sampleId=$sampleId status=$status"
                )
            }
        }

        clickSoundId = soundPool!!.load(
            this,
            R.raw.widget_stack_soft_click,
            1
        )

        screenSoundId = soundPool!!.load(
            this,
            R.raw.home_apps_swipe,
            1
        )

        // Start dedicated screen detection worker.
        screenWorker = HandlerThread("ScreenDetectionWorker").apply {
            start()
        }

        screenHandler = Handler(screenWorker!!.looper)

        // Establish initial screen state.
        screenHandler?.postDelayed(screenCheckRunnable, 300)

        Log.i("WidgetStackDiag", "SERVICE_CONNECTED")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        if (event.packageName?.toString() !=
            "com.sec.android.app.launcher"
        ) return

        // FAST PATH: Widget Stack detection.
        // No screen-tree scanning is performed here.
        if (event.eventType ==
            AccessibilityEvent.TYPE_VIEW_SELECTED
        ) {
            val deliveryDelay =
                android.os.SystemClock.uptimeMillis() - event.eventTime

            Log.i(
                "WidgetStackDiag",
                "STACK_EVENT_RECEIVED deliveryDelay=${deliveryDelay}ms"
            )

            var node: AccessibilityNodeInfo? = event.source
            var isWidgetStack = false

            for (level in 0..5) {
                if (node == null) break

                if (node.viewIdResourceName ==
                    "com.sec.android.app.launcher:id/stacked_widget_container"
                ) {
                    isWidgetStack = true
                    break
                }

                val parent = node.parent
                node.recycle()
                node = parent
            }

            node?.recycle()

            if (isWidgetStack && soundLoaded) {
                Log.i(
                    "WidgetStackDiag",
                    "STACK_SOUND_CALL uptime=${android.os.SystemClock.uptimeMillis()}"
                )

                val volume = getStackVolume()

                soundPool?.play(
                    clickSoundId,
                    volume,
                    volume,
                    1,
                    0,
                    1.0f
                )

                Log.i("WidgetStackDiag", "STACK_CLICK_PLAY")
            }
        }

        // SCREEN PATH: only schedule work.
        // Actual tree inspection happens on the separate worker.
        if (event.eventType ==
            AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
        ) {
            screenHandler?.let { handler ->
                handler.removeCallbacks(screenCheckRunnable)
                handler.postDelayed(screenCheckRunnable, 80)
            }
        }
    }

    private fun checkScreenTransition() {
        val root = rootInActiveWindow ?: return

        val currentScreen = try {
            detectVisibleScreen(root)
        } finally {
            root.recycle()
        }

        if (currentScreen == null) return

        val previousScreen = lastVisibleScreen

        if (
            previousScreen != null &&
            previousScreen != currentScreen
        ) {
            Log.i(
                "WidgetStackDiag",
                "SCREEN_CHANGED $previousScreen -> $currentScreen"
            )

            if (screenSoundLoaded) {
                val volume = getScreenVolume()

                soundPool?.play(
                    screenSoundId,
                    volume,
                    volume,
                    1,
                    0,
                    1.0f
                )

                Log.i(
                    "WidgetStackDiag",
                    "SCREEN_TRANSITION_SOUND_PLAY"
                )
            }
        }

        lastVisibleScreen = currentScreen
    }

    private fun detectVisibleScreen(
        root: AccessibilityNodeInfo
    ): String? {
        val appsNodes = root.findAccessibilityNodeInfosByViewId(
            "com.sec.android.app.launcher:id/apps_screen"
        )

        val homeNodes = root.findAccessibilityNodeInfosByViewId(
            "com.sec.android.app.launcher:id/home_screen"
        )

        val appsVisible = try {
            appsNodes.any { it.isVisibleToUser }
        } finally {
            appsNodes.forEach { it.recycle() }
        }

        val homeVisible = try {
            homeNodes.any { it.isVisibleToUser }
        } finally {
            homeNodes.forEach { it.recycle() }
        }

        return when {
            appsVisible && !homeVisible -> "APPS"
            homeVisible && !appsVisible -> "HOME"
            else -> null
        }
    }

    override fun onInterrupt() {
        Log.i("WidgetStackDiag", "Accessibility service interrupted")
    }

    override fun onDestroy() {
        screenHandler?.removeCallbacksAndMessages(null)

        screenWorker?.quitSafely()
        screenWorker = null
        screenHandler = null

        soundPool?.release()
        soundPool = null

        soundLoaded = false
        screenSoundLoaded = false
        lastVisibleScreen = null

        super.onDestroy()
    }
}

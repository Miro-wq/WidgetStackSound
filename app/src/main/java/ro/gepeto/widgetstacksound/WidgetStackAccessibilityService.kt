
package ro.gepeto.widgetstacksound

import android.accessibilityservice.AccessibilityService
import android.media.AudioAttributes
import android.media.SoundPool
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.util.Log

class WidgetStackAccessibilityService : AccessibilityService() {

    private var soundPool: SoundPool? = null
    private var clickSoundId: Int = 0
    private var soundLoaded = false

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
            if (status == 0 && sampleId == clickSoundId) {
                soundLoaded = true
                Log.i("WidgetStackDiag", "AUDIO_READY")
            } else {
                Log.e("WidgetStackDiag", "AUDIO_LOAD_FAILED status=$status")
            }
        }

        clickSoundId = soundPool!!.load(this, R.raw.widget_stack_soft_click, 1)

        Log.i("WidgetStackDiag", "SERVICE_CONNECTED")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        if (event.packageName?.toString() != "com.sec.android.app.launcher") return
        if (event.eventType != AccessibilityEvent.TYPE_VIEW_SELECTED) return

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

            node = node.parent
        }

        if (isWidgetStack && soundLoaded) {
            soundPool?.play(
                clickSoundId,
                0.03f,
                0.03f,
                1,
                0,
                1.0f
            )

            Log.i("WidgetStackDiag", "STACK_CLICK_PLAY")
        }
    }

    override fun onInterrupt() {
        Log.i("WidgetStackDiag", "Accessibility service interrupted")
    }

    override fun onDestroy() {
        soundPool?.release()
        soundPool = null
        soundLoaded = false
        super.onDestroy()
    }
}

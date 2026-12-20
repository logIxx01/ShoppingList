package kz.baibusin.shoppinglist.feedback

import android.media.AudioManager
import android.media.ToneGenerator
import android.util.Log

/**
 * Короткие звуковые сигналы интерфейса.
 * ToneGenerator генерирует тон программно, поэтому не нужны аудиофайлы в ресурсах.
 * Громкость берётся из системной громкости уведомлений.
 */
class SoundPlayer {

    // Создаём лениво: на некоторых устройствах ToneGenerator может не создаться — тогда просто без звука
    private val toneGenerator: ToneGenerator? by lazy {
        try {
            ToneGenerator(AudioManager.STREAM_NOTIFICATION, VOLUME)
        } catch (e: RuntimeException) {
            Log.w(TAG, "ToneGenerator недоступен", e)
            null
        }
    }

    /** Короткий сигнал «товар куплен». */
    fun playPurchased() {
        toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, DURATION_MS)
    }

    private companion object {
        const val TAG = "SoundPlayer"
        const val VOLUME = 70 // 0..100
        const val DURATION_MS = 150
    }
}

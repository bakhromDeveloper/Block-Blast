package uz.bakhrom.kubik.ui.game

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import uz.bakhrom.kubik.R

/** Qisqa o'yin tovushlari. Fayllar `res/raw` da, loyiha uchun generatsiya qilingan. */
class Sounds(context: Context) {
    private val pool = SoundPool.Builder()
        .setMaxStreams(3)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()
    private val place = pool.load(context, R.raw.place, 1)
    private val clear = pool.load(context, R.raw.clear, 1)
    private val over = pool.load(context, R.raw.over, 1)

    fun place() = play(place, 1f)

    /** Kombo oshgani sari tovush balandroq (tezroq) eshitiladi. */
    fun clear(combo: Int) = play(clear, (1f + 0.08f * (combo - 1)).coerceIn(1f, 1.6f))

    fun gameOver() = play(over, 1f)

    private fun play(id: Int, rate: Float) {
        pool.play(id, 1f, 1f, 1, 0, rate)
    }

    fun release() = pool.release()
}

package com.orbo.shared.speech

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.Locale
import java.util.concurrent.atomic.AtomicInteger
import kotlin.coroutines.resume

/** Android system TTS (the v1 baseline voice, docs/ml/README.md). One friendly voice is picked in SP1. */
class SystemTtsSpeaker(context: Context) : Speaker {
    private val ready = CompletableDeferred<Boolean>()
    private val counter = AtomicInteger()
    private val pending = HashMap<String, () -> Unit>()
    private val tts = TextToSpeech(context.applicationContext) { status -> ready.complete(status == TextToSpeech.SUCCESS) }

    init {
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String) {}
            override fun onDone(utteranceId: String) = finish(utteranceId)
            @Deprecated("Deprecated in Android")
            override fun onError(utteranceId: String) = finish(utteranceId)
            override fun onError(utteranceId: String, errorCode: Int) = finish(utteranceId)
        })
    }

    override suspend fun speak(text: String) {
        if (!ready.await()) return // no voice available: the caller still shows the caption or bubble
        tts.language = Locale.US
        val id = "orbo-${counter.incrementAndGet()}"
        suspendCancellableCoroutine { cont ->
            synchronized(pending) { pending[id] = { if (cont.isActive) cont.resume(Unit) } }
            val queued = tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, id)
            if (queued != TextToSpeech.SUCCESS) finish(id)
            cont.invokeOnCancellation { tts.stop(); finish(id) }
        }
    }

    override fun stop() {
        tts.stop()
        val all = synchronized(pending) { pending.values.toList().also { pending.clear() } }
        all.forEach { it() }
    }

    private fun finish(id: String) {
        synchronized(pending) { pending.remove(id) }?.invoke()
    }
}

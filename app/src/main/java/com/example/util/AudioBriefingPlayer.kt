package com.example.util

import android.content.Context
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.io.File
import java.util.Locale

data class AudioPlayerState(
    val isReady: Boolean = false,
    val isPlaying: Boolean = false,
    val isHindi: Boolean = false,
    val speed: Float = 1.0f,
    val currentTitle: String = "",
    val currentArticleId: String? = null,
    val downloadedIds: Set<String> = emptySet(),
    val statusMessage: String? = null
)

class AudioBriefingPlayer(private val context: Context) {

    private var tts: TextToSpeech? = null
    private var mediaPlayer: MediaPlayer? = null

    private val audioDir: File by lazy {
        File(context.filesDir, "audio").apply { mkdirs() }
    }

    private val _state = MutableStateFlow(AudioPlayerState(downloadedIds = scanDownloadedIds()))
    val state: StateFlow<AudioPlayerState> = _state.asStateFlow()

    init {
        runCatching {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            _state.update { it.copy(isPlaying = true) }
                        }

                        override fun onDone(utteranceId: String?) {
                            if (utteranceId?.startsWith("dl_") == true) {
                                _state.update {
                                    it.copy(
                                        downloadedIds = scanDownloadedIds(),
                                        statusMessage = "Offline audio saved"
                                    )
                                }
                            } else {
                                _state.update { it.copy(isPlaying = false) }
                            }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            _state.update {
                                it.copy(
                                    isPlaying = false,
                                    statusMessage = "Audio playback unavailable on this device"
                                )
                            }
                        }
                    })
                    _state.update { it.copy(isReady = true) }
                }
            }
        }.onFailure {
            _state.update { it.copy(isReady = false, statusMessage = "Text-to-Speech unavailable") }
        }
    }

    private fun scanDownloadedIds(): Set<String> {
        return audioDir.listFiles()
            ?.filter { it.extension == "wav" }
            ?.map { it.nameWithoutExtension }
            ?.toSet() ?: emptySet()
    }

    fun playArticle(articleId: String, title: String, script: String, hindi: Boolean) {
        stop()
        val offlineFile = File(audioDir, "${articleId}_${if (hindi) "hi" else "en"}.wav")
        if (offlineFile.exists() && offlineFile.length() > 0L) {
            playOfflineFile(articleId, title, hindi, offlineFile)
            return
        }

        val engine = tts ?: return
        val locale = if (hindi) Locale("hi", "IN") else Locale("en", "IN")
        engine.language = locale
        engine.setSpeechRate(_state.value.speed)
        _state.update {
            it.copy(
                currentArticleId = articleId,
                currentTitle = title,
                isHindi = hindi,
                isPlaying = true,
                statusMessage = null
            )
        }
        engine.speak(script, TextToSpeech.QUEUE_FLUSH, null, "play_$articleId")
    }

    private fun playOfflineFile(articleId: String, title: String, hindi: Boolean, file: File) {
        runCatching {
            mediaPlayer = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                prepare()
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                    playbackParams = playbackParams.setSpeed(_state.value.speed)
                }
                setOnCompletionListener {
                    _state.update { it.copy(isPlaying = false) }
                }
                start()
            }
            _state.update {
                it.copy(
                    currentArticleId = articleId,
                    currentTitle = "$title (Offline)",
                    isHindi = hindi,
                    isPlaying = true,
                    statusMessage = null
                )
            }
        }.onFailure {
            _state.update { it.copy(isPlaying = false, statusMessage = "Offline audio error") }
        }
    }

    fun downloadOfflineAudio(articleId: String, script: String, hindi: Boolean) {
        val engine = tts ?: return
        val locale = if (hindi) Locale("hi", "IN") else Locale("en", "IN")
        engine.language = locale
        val outFile = File(audioDir, "${articleId}_${if (hindi) "hi" else "en"}.wav")
        val res = engine.synthesizeToFile(script, null, outFile, "dl_${articleId}_${if (hindi) "hi" else "en"}")
        if (res == TextToSpeech.SUCCESS) {
            _state.update {
                it.copy(
                    downloadedIds = scanDownloadedIds() + "${articleId}_${if (hindi) "hi" else "en"}",
                    statusMessage = "Saving offline audio..."
                )
            }
        } else {
            _state.update { it.copy(statusMessage = "Device TTS synthesis unavailable") }
        }
    }

    fun setSpeed(newSpeed: Float) {
        _state.update { it.copy(speed = newSpeed) }
        tts?.setSpeechRate(newSpeed)
        runCatching {
            mediaPlayer?.let { mp ->
                if (mp.isPlaying && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                    mp.playbackParams = mp.playbackParams.setSpeed(newSpeed)
                }
            }
        }
    }

    fun stop() {
        runCatching { tts?.stop() }
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        mediaPlayer = null
        _state.update { it.copy(isPlaying = false) }
    }

    fun release() {
        stop()
        runCatching { tts?.shutdown() }
        tts = null
    }
}

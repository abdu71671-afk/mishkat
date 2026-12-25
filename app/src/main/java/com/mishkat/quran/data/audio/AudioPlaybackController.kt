package com.mishkat.quran.data.audio

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.mishkat.quran.R
import com.mishkat.quran.domain.model.AudioPlaybackState
import com.mishkat.quran.domain.model.RepeatModeOption
import com.mishkat.quran.domain.model.SleepTimerOption
import com.mishkat.quran.domain.model.Surah
import com.mishkat.quran.domain.model.VerifiedReciters
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AudioPlaybackController(
    private val context: Context,
    private val cacheManager: OfflineAudioCacheManager
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    private var player: Player? = null
    private var mediaController: MediaController? = null
    private var currentRepeatDone = 0
    private var pauseJob: Job? = null
    private var sleepTimerJob: Job? = null

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _state.update { it.copy(isPlaying = isPlaying) }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            _state.update {
                it.copy(isBuffering = playbackState == Player.STATE_BUFFERING)
            }
            if (playbackState == Player.STATE_ENDED) {
                handleAyahEnded()
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            _state.update {
                it.copy(
                    isPlaying = false,
                    isBuffering = false,
                    errorMessageRes = R.string.audio_playback_error
                )
            }
        }
    }

    init {
        connectToMediaSession()
    }

    private fun connectToMediaSession() {
        val token = SessionToken(context, ComponentName(context, MishkatAudioService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        future.addListener(
            {
                try {
                    val controller = future.get()
                    mediaController = controller
                    player?.removeListener(playerListener)
                    player = controller
                    controller.addListener(playerListener)
                } catch (_: Exception) {
                    ensureFallbackPlayer()
                }
            },
            ContextCompat.getMainExecutor(context)
        )
    }

    private fun ensureFallbackPlayer(): Player {
        player?.let { return it }
        val attrs = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
            .build()
        val exo = ExoPlayer.Builder(context)
            .setAudioAttributes(attrs, true)
            .setHandleAudioBecomingNoisy(true)
            .build()
        exo.addListener(playerListener)
        player = exo
        return exo
    }

    fun playSurahAyah(surah: Surah, startAyah: Int = 1) {
        currentRepeatDone = 0
        pauseJob?.cancel()
        val safeAyah = startAyah.coerceIn(1, surah.ayahCount)
        _state.update {
            it.copy(
                hasActiveSession = true,
                currentSurahId = surah.id,
                currentSurahNameArabic = surah.arabicName,
                currentAyahNumber = safeAyah,
                totalAyahsInSurah = surah.ayahCount,
                errorMessageRes = null
            )
        }
        startCurrentAyah()
    }

    fun togglePlayPause() {
        val p = player ?: ensureFallbackPlayer()
        if (!_state.value.hasActiveSession) {
            startCurrentAyah()
            return
        }
        if (p.isPlaying) {
            pauseJob?.cancel()
            p.pause()
        } else {
            p.play()
        }
    }

    fun nextAyah() {
        pauseJob?.cancel()
        currentRepeatDone = 0
        val s = _state.value
        if (s.currentAyahNumber < s.totalAyahsInSurah) {
            _state.update { it.copy(currentAyahNumber = it.currentAyahNumber + 1, errorMessageRes = null) }
            startCurrentAyah()
        } else if (s.sleepTimer == SleepTimerOption.END_OF_SURAH) {
            stopAndResetTimer()
        } else {
            player?.pause()
        }
    }

    fun previousAyah() {
        pauseJob?.cancel()
        currentRepeatDone = 0
        val s = _state.value
        if (s.currentAyahNumber > 1) {
            _state.update { it.copy(currentAyahNumber = it.currentAyahNumber - 1, errorMessageRes = null) }
            startCurrentAyah()
        } else {
            player?.seekTo(0L)
        }
    }

    fun selectReciter(reciterId: String) {
        _state.update { it.copy(currentReciterId = reciterId, errorMessageRes = null) }
        if (_state.value.hasActiveSession && _state.value.isPlaying) {
            startCurrentAyah()
        }
    }

    fun setRepeatMode(option: RepeatModeOption) {
        currentRepeatDone = 0
        _state.update { it.copy(repeatMode = option) }
    }

    fun setSilentPauseSeconds(seconds: Int) {
        _state.update { it.copy(silentPauseSeconds = seconds.coerceIn(0, 10)) }
    }

    fun setPlaybackSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.85f, 1.25f)
        _state.update { it.copy(playbackSpeed = clamped) }
        player?.setPlaybackSpeed(clamped)
    }

    fun setSleepTimer(option: SleepTimerOption) {
        sleepTimerJob?.cancel()
        _state.update {
            it.copy(
                sleepTimer = option,
                sleepTimerRemainingSeconds = (option.minutes ?: 0).coerceAtLeast(0) * 60
            )
        }
        val minutes = option.minutes
        if (minutes != null && minutes > 0) {
            sleepTimerJob = scope.launch {
                var remaining = minutes * 60
                while (remaining > 0) {
                    delay(1_000L)
                    remaining -= 1
                    _state.update { it.copy(sleepTimerRemainingSeconds = remaining) }
                }
                stopAndResetTimer()
            }
        }
    }

    fun stopAndDismiss() {
        pauseJob?.cancel()
        sleepTimerJob?.cancel()
        player?.stop()
        _state.update {
            it.copy(
                hasActiveSession = false,
                isPlaying = false,
                isBuffering = false,
                sleepTimer = SleepTimerOption.OFF,
                sleepTimerRemainingSeconds = 0,
                errorMessageRes = null
            )
        }
    }

    private fun stopAndResetTimer() {
        pauseJob?.cancel()
        player?.pause()
        _state.update {
            it.copy(
                isPlaying = false,
                sleepTimer = SleepTimerOption.OFF,
                sleepTimerRemainingSeconds = 0
            )
        }
    }

    private fun handleAyahEnded() {
        val s = _state.value
        val shouldRepeatCurrent = when (s.repeatMode) {
            RepeatModeOption.INFINITE -> true
            else -> {
                currentRepeatDone += 1
                currentRepeatDone < s.repeatMode.count
            }
        }

        val delayMs = s.silentPauseSeconds * 1_000L
        pauseJob?.cancel()
        pauseJob = scope.launch {
            if (delayMs > 0L) delay(delayMs)
            if (shouldRepeatCurrent) {
                startCurrentAyah()
            } else {
                currentRepeatDone = 0
                nextAyah()
            }
        }
    }

    private fun startCurrentAyah() {
        val s = _state.value
        val reciter = VerifiedReciters.byId(s.currentReciterId)
        val localFile = cacheManager.getCachedAyahFileIfExists(
            reciterId = reciter.id,
            surahId = s.currentSurahId,
            ayahNumber = s.currentAyahNumber
        )
        val mediaUri = if (localFile != null) {
            Uri.fromFile(localFile)
        } else {
            Uri.parse(EveryAyahUrlBuilder.buildAyahUrl(reciter, s.currentSurahId, s.currentAyahNumber))
        }

        val metadata = MediaMetadata.Builder()
            .setTitle("سورة ${s.currentSurahNameArabic} — الآية ${s.currentAyahNumber}")
            .setArtist(reciter.nameArabic)
            .build()

        val mediaItem = MediaItem.Builder()
            .setUri(mediaUri)
            .setMediaMetadata(metadata)
            .build()

        val p = player ?: ensureFallbackPlayer()
        p.setMediaItem(mediaItem)
        p.setPlaybackSpeed(s.playbackSpeed)
        p.prepare()
        p.play()

        _state.update {
            it.copy(
                hasActiveSession = true,
                isPlayingOfflineCache = localFile != null,
                errorMessageRes = null
            )
        }
    }

    fun release() {
        pauseJob?.cancel()
        sleepTimerJob?.cancel()
        mediaController?.release()
        mediaController = null
        player?.release()
        player = null
    }
}

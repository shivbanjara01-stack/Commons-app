package com.example.data.media

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.util.Log
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class SongSource {
  BUILTIN_RAW,
  SHARED_REMOTE,
  DEVICE_LOCAL,
}

data class RoyalSong(
  val id: String,
  val title: String,
  val artist: String,
  val category: String,
  val durationSec: Int,
  val coverGradientIndex: Int,
  val source: SongSource,
  val rawResId: Int? = null,
  val audioUrl: String? = null,
  val contentUri: String? = null,
  val addedByName: String = "Royal",
)

data class AudioPlaybackState(
  val currentSong: RoyalSong? = null,
  val queue: List<RoyalSong> = emptyList(),
  val isPlaying: Boolean = false,
  val isBuffering: Boolean = false,
  val positionMs: Long = 0L,
  val durationMs: Long = 0L,
  val shuffleEnabled: Boolean = false,
  val repeatOne: Boolean = false,
  val errorMessage: String? = null,
)

class RoyalAudioPlayer(context: Context) {
  private val appContext = context.applicationContext
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

  private val _state = MutableStateFlow(AudioPlaybackState())
  val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

  private var mediaPlayer: MediaPlayer? = null
  private var progressJob: Job? = null

  fun playSong(song: RoyalSong, queue: List<RoyalSong>) {
    val activeQueue = if (queue.any { it.id == song.id }) queue else listOf(song) + queue
    releasePlayer()

    _state.update {
      it.copy(
        currentSong = song,
        queue = activeQueue,
        isPlaying = false,
        isBuffering = true,
        positionMs = 0L,
        durationMs = song.durationSec * 1000L,
        errorMessage = null,
      )
    }

    try {
      val player = MediaPlayer().apply {
        setAudioAttributes(
          AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
        )
        setOnPreparedListener { mp ->
          val totalDuration = runCatching { mp.duration.toLong().coerceAtLeast(0L) }.getOrDefault(0L)
          mp.start()
          _state.update {
            it.copy(
              isPlaying = true,
              isBuffering = false,
              durationMs = if (totalDuration > 0L) totalDuration else it.durationMs,
              errorMessage = null,
            )
          }
          startProgressTicker()
        }
        setOnCompletionListener {
          handleTrackCompleted()
        }
        setOnErrorListener { _, what, extra ->
          Log.w(TAG, "MediaPlayer error what=$what extra=$extra for ${song.title}")
          stopProgressTicker()
          _state.update {
            it.copy(
              isPlaying = false,
              isBuffering = false,
              errorMessage = "Could not play \"${song.title}\". Check file or audio link.",
            )
          }
          true
        }
      }

      when (song.source) {
        SongSource.BUILTIN_RAW -> {
          val resId = song.rawResId ?: error("Missing audio resource")
          val afd = appContext.resources.openRawResourceFd(resId)
          afd.use {
            player.setDataSource(it.fileDescriptor, it.startOffset, it.length)
          }
          player.prepare()
          val totalDuration = runCatching { player.duration.toLong().coerceAtLeast(0L) }.getOrDefault(0L)
          player.start()
          mediaPlayer = player
          _state.update {
            it.copy(
              isPlaying = true,
              isBuffering = false,
              durationMs = if (totalDuration > 0L) totalDuration else song.durationSec * 1000L,
            )
          }
          startProgressTicker()
          return
        }

        SongSource.DEVICE_LOCAL -> {
          val uriStr = song.contentUri ?: error("Missing device URI")
          player.setDataSource(appContext, Uri.parse(uriStr))
          mediaPlayer = player
          player.prepareAsync()
        }

        SongSource.SHARED_REMOTE -> {
          val url = song.audioUrl ?: error("Missing stream URL")
          player.setDataSource(url)
          mediaPlayer = player
          player.prepareAsync()
        }
      }
    } catch (e: Exception) {
      Log.w(TAG, "Failed to start playback for ${song.title}", e)
      releasePlayer()
      _state.update {
        it.copy(
          isPlaying = false,
          isBuffering = false,
          errorMessage = e.localizedMessage ?: "Unable to play this song.",
        )
      }
    }
  }

  fun togglePlayPause() {
    val player = mediaPlayer
    val current = _state.value.currentSong ?: return
    if (player == null) {
      playSong(current, _state.value.queue)
      return
    }
    if (_state.value.isBuffering) return

    runCatching {
      if (player.isPlaying) {
        player.pause()
        stopProgressTicker()
        _state.update { it.copy(isPlaying = false) }
      } else {
        player.start()
        _state.update { it.copy(isPlaying = true, errorMessage = null) }
        startProgressTicker()
      }
    }.onFailure {
      playSong(current, _state.value.queue)
    }
  }

  fun seekTo(positionMs: Long) {
    val player = mediaPlayer ?: return
    if (_state.value.isBuffering) return
    val clamped = positionMs.coerceIn(0L, _state.value.durationMs.coerceAtLeast(1L))
    runCatching {
      player.seekTo(clamped.toInt())
      _state.update { it.copy(positionMs = clamped) }
    }
  }

  fun playNext() {
    val snapshot = _state.value
    val queue = snapshot.queue
    if (queue.isEmpty()) return
    val currentId = snapshot.currentSong?.id
    val nextSong = if (snapshot.shuffleEnabled && queue.size > 1) {
      queue.filter { it.id != currentId }.random()
    } else {
      val idx = queue.indexOfFirst { it.id == currentId }
      val nextIdx = if (idx < 0) 0 else (idx + 1) % queue.size
      queue[nextIdx]
    }
    playSong(nextSong, queue)
  }

  fun playPrevious() {
    val snapshot = _state.value
    val queue = snapshot.queue
    if (queue.isEmpty()) return
    if (snapshot.positionMs > 3000L) {
      seekTo(0L)
      return
    }
    val currentId = snapshot.currentSong?.id
    val idx = queue.indexOfFirst { it.id == currentId }
    val prevIdx = if (idx <= 0) queue.lastIndex else idx - 1
    playSong(queue[prevIdx], queue)
  }

  fun toggleShuffle() {
    _state.update { it.copy(shuffleEnabled = !it.shuffleEnabled) }
  }

  fun toggleRepeatOne() {
    _state.update { it.copy(repeatOne = !it.repeatOne) }
  }

  fun updateQueue(queue: List<RoyalSong>) {
    _state.update { state ->
      if (state.currentSong == null) state.copy(queue = queue)
      else {
        val merged = if (queue.any { it.id == state.currentSong.id }) queue else listOf(state.currentSong) + queue
        state.copy(queue = merged)
      }
    }
  }

  fun stopAndClear() {
    releasePlayer()
    _state.update {
      AudioPlaybackState(
        shuffleEnabled = it.shuffleEnabled,
        repeatOne = it.repeatOne,
      )
    }
  }

  fun clearError() {
    _state.update { it.copy(errorMessage = null) }
  }

  fun release() {
    releasePlayer()
  }

  private fun handleTrackCompleted() {
    stopProgressTicker()
    val snapshot = _state.value
    val current = snapshot.currentSong
    if (snapshot.repeatOne && current != null) {
      playSong(current, snapshot.queue)
      return
    }
    if (snapshot.queue.size > 1) {
      playNext()
    } else {
      _state.update { it.copy(isPlaying = false, positionMs = 0L) }
    }
  }

  private fun startProgressTicker() {
    progressJob?.cancel()
    progressJob = scope.launch {
      while (isActive) {
        val player = mediaPlayer
        if (player != null) {
          val pos = runCatching { player.currentPosition.toLong() }.getOrDefault(0L)
          val dur = runCatching { player.duration.toLong() }.getOrDefault(0L)
          _state.update {
            it.copy(
              positionMs = pos.coerceAtLeast(0L),
              durationMs = if (dur > 0L) dur else it.durationMs,
            )
          }
        }
        delay(250L)
      }
    }
  }

  private fun stopProgressTicker() {
    progressJob?.cancel()
    progressJob = null
  }

  private fun releasePlayer() {
    stopProgressTicker()
    mediaPlayer?.let { mp ->
      runCatching {
        if (mp.isPlaying) mp.stop()
      }
      runCatching { mp.reset() }
      runCatching { mp.release() }
    }
    mediaPlayer = null
  }

  companion object {
    private const val TAG = "RoyalAudioPlayer"

    val BUILTIN_SONGS: List<RoyalSong> = listOf(
      RoyalSong(
        id = "builtin_royal_sunrise",
        title = "Royal Sunrise",
        artist = "Royal Studio",
        category = "Royal Mix",
        durationSec = 12,
        coverGradientIndex = 0,
        source = SongSource.BUILTIN_RAW,
        rawResId = R.raw.royal_sunrise,
        addedByName = "Royal Official",
      ),
      RoyalSong(
        id = "builtin_midnight_rain",
        title = "Midnight Rain",
        artist = "Lo-Fi Nights",
        category = "Lo-Fi",
        durationSec = 12,
        coverGradientIndex = 1,
        source = SongSource.BUILTIN_RAW,
        rawResId = R.raw.midnight_rain,
        addedByName = "Royal Official",
      ),
      RoyalSong(
        id = "builtin_jaipur_breeze",
        title = "Jaipur Breeze",
        artist = "Acoustic Strings",
        category = "Hindi Vibes",
        durationSec = 12,
        coverGradientIndex = 2,
        source = SongSource.BUILTIN_RAW,
        rawResId = R.raw.jaipur_breeze,
        addedByName = "Royal Official",
      ),
      RoyalSong(
        id = "builtin_starlight_echo",
        title = "Starlight Echo",
        artist = "Telegram Wave",
        category = "Chill",
        durationSec = 12,
        coverGradientIndex = 3,
        source = SongSource.BUILTIN_RAW,
        rawResId = R.raw.starlight_echo,
        addedByName = "Royal Official",
      ),
      RoyalSong(
        id = "builtin_evening_raga",
        title = "Evening Raga",
        artist = "Yaman Flute",
        category = "Devotional",
        durationSec = 12,
        coverGradientIndex = 4,
        source = SongSource.BUILTIN_RAW,
        rawResId = R.raw.evening_raga,
        addedByName = "Royal Official",
      ),
      RoyalSong(
        id = "builtin_golden_horizon",
        title = "Golden Horizon",
        artist = "Royal Beats",
        category = "Pop",
        durationSec = 12,
        coverGradientIndex = 5,
        source = SongSource.BUILTIN_RAW,
        rawResId = R.raw.golden_horizon,
        addedByName = "Royal Official",
      ),
    )
  }
}

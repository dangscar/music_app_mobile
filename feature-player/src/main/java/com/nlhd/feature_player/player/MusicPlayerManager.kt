package com.nlhd.feature_player.player

import android.content.ComponentName
import android.content.Context
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer
import android.net.Uri
import android.util.Log
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.Player
import androidx.media3.common.text.Cue
import androidx.media3.common.text.CueGroup
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import com.nlhd.domain.models.songs.Song
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.collections.set

@Singleton
class MusicPlayerManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private val mediaController: MediaController?
        get() = if (controllerFuture?.isDone == true) controllerFuture?.get() else null

    private val _currentSong = MutableStateFlow<Song?>(null)
    val currentSong: StateFlow<Song?> = _currentSong.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _progress = MutableStateFlow(0L)
    val progress: StateFlow<Long> = _progress.asStateFlow()

    private val _duration = MutableStateFlow(0L)
    val duration: StateFlow<Long> = _duration.asStateFlow()

    private val _repeatMode = MutableStateFlow(Player.REPEAT_MODE_OFF)
    val repeatMode: StateFlow<Int> = _repeatMode.asStateFlow()

    private val _currentCueText = MutableStateFlow("")
    val currentCueText: StateFlow<String> = _currentCueText.asStateFlow()

    private val _playlist = MutableStateFlow<List<Song>>(emptyList())
    val playlist: StateFlow<List<Song>> = _playlist.asStateFlow()

    private val _hasNext = MutableStateFlow(false)
    val hasNext: StateFlow<Boolean> = _hasNext.asStateFlow()

    private val _hasPrevious = MutableStateFlow(false)
    val hasPrevious: StateFlow<Boolean> = _hasPrevious.asStateFlow()

    private val _shuffleModeEnabled = MutableStateFlow(false)
    val shuffleModeEnabled: StateFlow<Boolean> = _shuffleModeEnabled.asStateFlow()

    private var progressJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main + Job())

    init {
        initializeController()
    }

    private fun initializeController() {
        val sessionToken = SessionToken(context, ComponentName(context, MusicService::class.java))
        controllerFuture = MediaController.Builder(context, sessionToken).buildAsync()
        controllerFuture?.addListener({
            setupPlayerListener()
        }, MoreExecutors.directExecutor())
    }

    private fun setupPlayerListener() {
        mediaController?.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                _isPlaying.value = playing
                if (playing) {
                    startProgressUpdate()
                } else {
                    stopProgressUpdate()
                }
            }

            override fun onPlaybackStateChanged(state: Int) {
                if (state == Player.STATE_READY) {
                    val duration = mediaController?.duration ?: 0L
                    _duration.value = if (duration > 0) duration else 0L
                }
            }

            override fun onRepeatModeChanged(repeatMode: Int) {
                _repeatMode.value = repeatMode
            }

            override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
                _shuffleModeEnabled.value = shuffleModeEnabled
            }

            @UnstableApi
            override fun onCues(cueGroup: CueGroup) {
                if (cueGroup.cues.isNotEmpty()) {
                    _currentCueText.value = cueGroup.cues[0].text?.toString() ?: ""
                } else {
                    _currentCueText.value = ""
                }
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                val currentMediaItemIndex = mediaController?.currentMediaItemIndex ?: -1
                val currentPlaylist = _playlist.value
                if (currentMediaItemIndex != -1 && currentMediaItemIndex < currentPlaylist.size) {
                    _currentSong.value = currentPlaylist[currentMediaItemIndex]
                }
                // Cập nhật duration của bài mới
                val duration = mediaController?.duration
                if (duration != null) {
                    _duration.value = if (duration != C.TIME_UNSET && duration > 0) {
                        duration
                    } else {
                        0L
                    }
                }

                // Reset progress
                _progress.value = 0L
                updateNavigationStates()
            }

            override fun onTimelineChanged(timeline: androidx.media3.common.Timeline, reason: Int) {
                updateNavigationStates()
            }


        })
    }

    private fun updateNavigationStates() {
        mediaController?.let {
            _hasNext.value = it.hasNextMediaItem()
            _hasPrevious.value = it.hasPreviousMediaItem()
        }
    }

    @androidx.annotation.OptIn(UnstableApi::class)
    fun playSong(song: Song) {
        setPlaylist(listOf(song), 0)
    }

    @androidx.annotation.OptIn(UnstableApi::class)
    fun setPlaylist(songs: List<Song>, startIndex: Int) {
        val currentMediaItemIndex = mediaController?.currentMediaItemIndex ?: -1
        val currentPosition = mediaController?.currentPosition ?: 0L

        _playlist.value = songs
        val mediaItems = songs.map { song ->
            val metadata = MediaMetadata.Builder()
                .setTitle(song.title)
                .setArtist(song.artistIds.joinToString(", ") { it.name })
                .setArtworkUri(Uri.parse(song.coverImage))
                .build()

            MediaItem.Builder()
                .setMediaId(song._id)
                .setUri(song.audioUrl)
                .setMediaMetadata(metadata)
                .build()
        }

        mediaController?.apply {
            // Check if we are already playing this song at this index
            val isSameSong = currentMediaItemIndex == startIndex && mediaItemCount > startIndex &&
                             songs.getOrNull(startIndex)?._id == _playlist.value.getOrNull(currentMediaItemIndex)?._id

            setMediaItems(mediaItems, startIndex, 0)
            prepare()
            play()
        }
    }

    @androidx.annotation.OptIn(UnstableApi::class)
    fun addSongsToQueue(songs: List<Song>) {
        val currentPlaylist = _playlist.value
        val currentSize = currentPlaylist.size
        if (currentSize >= 4) return

        // Filter out songs already in the playlist to avoid duplicates
        val newSongs = songs.filter { newSong -> currentPlaylist.none { it._id == newSong._id } }
        if (newSongs.isEmpty()) return

        // Limit to 4 items in total
        val songsToAdd = newSongs.take(4 - currentSize)
        if (songsToAdd.isEmpty()) return

        _playlist.value = currentPlaylist + songsToAdd
        
        val mediaItems = songsToAdd.map { song ->
            val metadata = MediaMetadata.Builder()
                .setTitle(song.title)
                .setArtist(song.artistIds.joinToString(", ") { it.name })
                .setArtworkUri(Uri.parse(song.coverImage))
                .build()

            MediaItem.Builder()
                .setMediaId(song._id)
                .setUri(song.audioUrl)
                .setMediaMetadata(metadata)
                .build()
        }
        
        mediaController?.addMediaItems(mediaItems)
    }

    fun skipToNext() {
        mediaController?.seekToNext()
    }

    fun skipToPrevious() {
        mediaController?.seekToPrevious()
    }

    fun skipToIndex(index: Int) {
        mediaController?.seekTo(index, C.TIME_UNSET)
    }

    fun pause() {
        mediaController?.pause()
    }

    fun resume() {
        mediaController?.play()
    }

    fun toggleRepeatMode() {
        mediaController?.let {
            val nextMode = when (it.repeatMode) {
                Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                Player.REPEAT_MODE_ONE -> Player.REPEAT_MODE_OFF
                else -> Player.REPEAT_MODE_OFF
            }
            it.repeatMode = nextMode
        }
    }

    fun toggleShuffleMode() {
        mediaController?.let {
            it.shuffleModeEnabled = !it.shuffleModeEnabled
        }
    }

    fun seekTo(position: Long) {
        mediaController?.seekTo(position)
    }

    fun updateFavoriteStatus(isFavorite: Boolean) {
        _currentSong.value = _currentSong.value?.copy(isFavorite = isFavorite)
    }

    private fun startProgressUpdate() {
        stopProgressUpdate()
        progressJob = scope.launch {
            while (true) {
                _progress.value = mediaController?.currentPosition ?: 0L
                delay(1000)
            }
        }
    }

    private fun stopProgressUpdate() {
        progressJob?.cancel()
    }

    fun release() {
        stopProgressUpdate()
        controllerFuture?.let {
            MediaController.releaseFuture(it)
        }
    }
}

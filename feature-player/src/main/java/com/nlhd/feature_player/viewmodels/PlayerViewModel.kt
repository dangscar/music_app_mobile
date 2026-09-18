package com.nlhd.feature_player.viewmodels

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import com.nlhd.domain.models.songs.Song
import com.nlhd.domain.models.songs.SongRandomResponse
import com.nlhd.domain.repository.SongRepository
import com.nlhd.feature_player.player.MusicPlayerManager
import com.nlhd.feature_player.player.PlayerCacheManager
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlayerViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val playerManager: MusicPlayerManager,
    private val songRepository: SongRepository
) : ViewModel() {

    val currentSong: StateFlow<Song?> = playerManager.currentSong
    val isPlaying: StateFlow<Boolean> = playerManager.isPlaying
    val progress: StateFlow<Long> = playerManager.progress
    val duration: StateFlow<Long> = playerManager.duration
    val repeatMode: StateFlow<Int> = playerManager.repeatMode
    val currentCueText: StateFlow<String> = playerManager.currentCueText
    val hasNext: StateFlow<Boolean> = playerManager.hasNext
    val hasPrevious: StateFlow<Boolean> = playerManager.hasPrevious
    val playlist: StateFlow<List<Song>> = playerManager.playlist
    val shuffleModeEnabled: StateFlow<Boolean> = playerManager.shuffleModeEnabled

    var videoPlayer: ExoPlayer? = null
        private set

    private var currentVideoUrl: String? = null

    @androidx.annotation.OptIn(UnstableApi::class)
    fun setupVideoPlayer(url: String?) {
        if (url == currentVideoUrl && videoPlayer != null) return

        // Release existing player if any
        releaseVideoPlayer()
        currentVideoUrl = url

        if (url.isNullOrEmpty()) return

        val dataSourceFactory = PlayerCacheManager.getDataSourceFactory(context)
        val mediaSourceFactory = DefaultMediaSourceFactory(context)
            .setDataSourceFactory(dataSourceFactory)

        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                2000,  // minBufferMs: 2s (Fast start)
                5000,  // maxBufferMs: 5s
                1000,  // bufferForPlaybackMs: 1s
                1500   // bufferForPlaybackAfterRebufferMs: 1.5s
            )
            .setBackBuffer(5000, true) // Keep 5s in back buffer for smooth looping
            .build()

        videoPlayer = ExoPlayer.Builder(context)
            .setMediaSourceFactory(mediaSourceFactory)
            .setLoadControl(loadControl)
            .build().apply {
                addListener(object : Player.Listener {
                    override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                        Log.e("PlayerState", "Error: ${error.errorCodeName}", error)
                    }
                    override fun onPlaybackStateChanged(state: Int) {
                        val stateName = when(state) {
                            Player.STATE_BUFFERING -> "BUFFERING"
                            Player.STATE_READY -> "READY"
                            Player.STATE_ENDED -> "ENDED"
                            Player.STATE_IDLE -> "IDLE"
                            else -> "UNKNOWN"
                        }
                    }
                })
                val mediaItem = MediaItem.fromUri(url)
                setMediaItem(mediaItem)
                volume = 0f
                repeatMode = Player.REPEAT_MODE_ONE
                prepare()
                playWhenReady = true
            }
    }

    private fun releaseVideoPlayer() {
        videoPlayer?.release()
        videoPlayer = null
    }

    fun playSong(song: Song) {
        playerManager.playSong(song)
    }

    fun setPlaylist(songs: List<Song>, startIndex: Int) {
        playerManager.setPlaylist(songs, startIndex)
    }

    fun addSongsToQueue(songs: List<Song>) {
        playerManager.addSongsToQueue(songs)
    }

    fun skipToNext() {
        playerManager.skipToNext()
    }

    fun skipToPrevious() {
        playerManager.skipToPrevious()
    }

    fun skipToIndex(index: Int) {
        playerManager.skipToIndex(index)
    }

    fun togglePlayPause() {
        if (isPlaying.value) {
            playerManager.pause()
        } else {
            playerManager.resume()
        }
    }

    fun toggleRepeatMode() {
        playerManager.toggleRepeatMode()
    }

    fun toggleShuffleMode() {
        playerManager.toggleShuffleMode()
    }

    fun seekTo(position: Long) {
        playerManager.seekTo(position)
    }

    fun toggleFavorite() {
        val song = currentSong.value ?: return
        viewModelScope.launch {
            songRepository.toggleFavorite(song._id).onSuccess { response ->
                playerManager.updateFavoriteStatus(response.isFavorite)
            }.onFailure {
                Log.d("AAA", "Failed to toggle favorite", it)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        releaseVideoPlayer()
    }
}

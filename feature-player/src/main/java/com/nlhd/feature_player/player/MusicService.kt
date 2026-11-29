package com.nlhd.feature_player.player

import android.content.Intent
import android.media.AudioManager
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer
import android.util.Log
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MusicService : MediaSessionService() {
    private var mediaSession: MediaSession? = null

    // Lưu trữ các hiệu ứng để tránh tạo lặp và giải phóng khi cần
    private var currentEqualizer: Equalizer? = null
    private var currentBassBoost: BassBoost? = null
    private var currentLoudnessEnhancer: LoudnessEnhancer? = null
    private var currentAudioSessionId: Int = AudioManager.ERROR

    @Inject
    lateinit var dataSourceFactory: DataSource.Factory

    @UnstableApi
    override fun onCreate() {
        super.onCreate()
        val mediaSourceFactory = DefaultMediaSourceFactory(this)
            .setDataSourceFactory(dataSourceFactory)

        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                1500, // minBufferMs
                5000, // maxBufferMs
                500,  // bufferForPlaybackMs
                1000  // bufferForPlaybackAfterRebufferMs
            ).build()
        val player = ExoPlayer.Builder(this)
            .setLoadControl(loadControl)
            .setMediaSourceFactory(mediaSourceFactory)
            .build()
            
        /*player.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) {
                    val audioSessionId = player.audioSessionId
                    
                    // Chỉ tạo lại nếu AudioSessionId thay đổi
                    if (audioSessionId != AudioManager.ERROR && audioSessionId != currentAudioSessionId) {
                        releaseEffects()
                        currentAudioSessionId = audioSessionId
                        
                        try {
                            currentEqualizer = Equalizer(0, audioSessionId).apply {
                                enabled = true
                                for (i in 0 until numberOfBands) {
                                    val freq = getCenterFreq(i.toShort()) / 1000
                                    when {
                                        freq < 200 -> setBandLevel(i.toShort(), 1900)
                                        freq in 200..3000 -> setBandLevel(i.toShort(), 1000)
                                        else -> setBandLevel(i.toShort(), 0)
                                    }
                                }
                            }

                            currentBassBoost = BassBoost(0, audioSessionId).apply {
                                setStrength(2000.toShort())
                                enabled = true
                            }

                            // Giảm targetGain từ 1800 xuống mức an toàn hơn (ví dụ 400-600) để không bị quá lớn
                            currentLoudnessEnhancer = LoudnessEnhancer(audioSessionId).apply {
                                setTargetGain(2800)
                                enabled = true
                            }


                        } catch (e: Exception) {
                        }
                    }
                }
            }
        })*/
        
        mediaSession = MediaSession.Builder(this, player).build()
    }

    private fun releaseEffects() {
        try {
            currentEqualizer?.release()
            currentBassBoost?.release()
            currentLoudnessEnhancer?.release()
        } catch (e: Exception) {
            Log.e("AAA", "Error releasing effects", e)
        } finally {
            currentEqualizer = null
            currentBassBoost = null
            currentLoudnessEnhancer = null
        }
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        return mediaSession
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = mediaSession?.player
        if (player != null) {
            if (!player.playWhenReady || player.mediaItemCount == 0) {
                stopSelf()
            }
        }
    }

    override fun onDestroy() {
        releaseEffects()
        mediaSession?.run {
            player.release()
            release()
        }
        mediaSession = null
        super.onDestroy()
    }
}

package com.nlhd.feature_settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.nlhd.feature_settings.databinding.FragmentPlaybackSettingsBinding

class PlaybackSettingsFragment : Fragment() {

    private var _binding: FragmentPlaybackSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPlaybackSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.header.tvTitle.text = "Playback"
        
        binding.headerTrackTransitions.tvHeader.text = "Track transitions"
        binding.switchGaplessPlayback.tvTitle.text = "Gapless playback"
        binding.switchAutoplay.tvTitle.text = "Autoplay"
        
        binding.headerListeningControls.tvHeader.text = "Listening controls"
        binding.switchMonoAudio.tvTitle.text = "Mono audio"
        binding.switchDeviceBroadcastStatus.tvTitle.text = "Device broadcast status"
        
        binding.headerVideoControls.tvHeader.text = "Video controls"
        binding.switchLargerVideo.tvTitle.text = "Larger video in Now Playing Bar"

        binding.header.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

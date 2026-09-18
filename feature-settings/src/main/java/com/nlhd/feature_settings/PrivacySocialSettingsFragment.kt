package com.nlhd.feature_settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.nlhd.feature_settings.databinding.FragmentPrivacySocialSettingsBinding

class PrivacySocialSettingsFragment : Fragment() {

    private var _binding: FragmentPrivacySocialSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPrivacySocialSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.header.tvTitle.text = "Privacy & Social"
        
        binding.headerListeningVisibility.tvHeader.text = "Listening visibility"
        
        binding.switchPrivateSession.tvTitle.text = "Private session"
        binding.switchPrivateSession.tvSubtitle.text = "Start a private session to listen anonymously"
        binding.switchPrivateSession.tvSubtitle.visibility = View.VISIBLE
        
        binding.switchListeningActivity.tvTitle.text = "Listening activity"
        binding.switchListeningActivity.tvSubtitle.text = "Share what you listen to with your followers"
        binding.switchListeningActivity.tvSubtitle.visibility = View.VISIBLE
        
        binding.switchRecentlyPlayed.tvTitle.text = "Recently played artists"
        
        binding.headerPlaylistVisibility.tvHeader.text = "Playlist visibility"
        
        binding.switchPublicPlaylists.tvTitle.text = "Public playlists"
        
        binding.switchPlaylistsOnProfile.tvTitle.text = "Playlists appear on your profile"

        binding.header.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

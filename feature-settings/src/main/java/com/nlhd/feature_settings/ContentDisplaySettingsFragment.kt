package com.nlhd.feature_settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.nlhd.feature_settings.databinding.FragmentContentDisplaySettingsBinding

class ContentDisplaySettingsFragment : Fragment() {

    private var _binding: FragmentContentDisplaySettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentContentDisplaySettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.header.tvTitle.text = "Content & Display"
        
        binding.headerVideosCanvas.tvHeader.text = "Videos and Canvas"
        binding.switchCanvas.tvTitle.text = "Canvas"
        binding.switchCanvas.tvSubtitle.text = "Turn on short, repeating visuals on tracks"
        binding.switchCanvas.tvSubtitle.visibility = View.VISIBLE
        
        binding.switchOtherVideos.tvTitle.text = "Other videos"
        
        binding.headerContentPreferences.tvHeader.text = "Content preferences"
        binding.switchExplicitContent.tvTitle.text = "Allow explicit content"
        
        binding.headerDisplayPreferences.tvHeader.text = "Display preferences"
        binding.switchUnplayableSongs.tvTitle.text = "Show unplayable songs"

        binding.header.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

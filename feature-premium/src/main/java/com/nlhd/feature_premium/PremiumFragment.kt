package com.nlhd.feature_premium

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.doOnLayout
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.nlhd.feature_player.viewmodels.PlayerViewModel
import com.nlhd.feature_premium.databinding.FragmentPremiumBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class PremiumFragment : Fragment() {

    private var _binding: FragmentPremiumBinding? = null
    private val binding get() = _binding!!

    private val playerViewModel: PlayerViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPremiumBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setUpPadding()
    }

    private fun setUpPadding() {
        val bottomNav = requireActivity().findViewById<View>(
            resources.getIdentifier("bottomNav", "id", requireActivity().packageName)
        )
        val minPlayer = requireActivity().findViewById<View>(
            resources.getIdentifier("clMiniPlayer", "id", requireActivity().packageName)
        )

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                playerViewModel.currentSong.collectLatest { song ->
                    bottomNav?.doOnLayout { nav ->
                        val navHeight = nav.height
                        if (song != null) {
                            minPlayer?.doOnLayout { player ->
                                binding.nsvPremium.clipToPadding = false
                                binding.nsvPremium.updatePadding(bottom = navHeight + player.height)
                            } ?: run {
                                binding.nsvPremium.clipToPadding = false
                                binding.nsvPremium.updatePadding(bottom = navHeight)
                            }
                        } else {
                            binding.nsvPremium.clipToPadding = false
                            binding.nsvPremium.updatePadding(bottom = navHeight)
                        }
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

package com.nlhd.feature_home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.doOnLayout
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import com.nlhd.feature_home.SongAdapter.Companion.TYPE_HEADER
import com.nlhd.feature_home.SongAdapter.Companion.TYPE_SONG_PLAYBACK
import com.nlhd.feature_home.databinding.FragmentHomePlaceholderBinding
import com.nlhd.feature_player.viewmodels.PlayerViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.getValue

@AndroidEntryPoint
class HomeMusicFragment : Fragment() {
    private var _binding: FragmentHomePlaceholderBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomePartViewModel by viewModels()
    private val playerViewModel: PlayerViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomePlaceholderBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setUpPaddingNavigationView()
        observeViewModel()
    }

    private fun setUpPaddingNavigationView() {
        val bottomNav = requireActivity().findViewById<View>(resources.getIdentifier("bottomNav", "id", requireActivity().packageName))
        val minPlayer = requireActivity().findViewById<View>(resources.getIdentifier("clMiniPlayer", "id", requireActivity().packageName))

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                playerViewModel.currentSong.collectLatest { song ->
                    bottomNav?.doOnLayout { nav ->
                        val navHeight = nav.height
                        if (song != null) {
                            minPlayer?.doOnLayout { player ->
                                binding.rvSongs.clipToPadding = false
                                binding.rvSongs.updatePadding(bottom = navHeight + player.height)
                            } ?: binding.rvSongs.updatePadding(bottom = navHeight)
                        } else {
                            binding.rvSongs.clipToPadding = false
                            binding.rvSongs.updatePadding(bottom = navHeight)
                        }
                    }
                }
            }
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.randomSongs.collect { result ->
                    result?.onSuccess { response ->
                        binding.progressBar.visibility = View.GONE
                        val layoutManager = GridLayoutManager(requireContext(), 2)
                        layoutManager.spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
                            override fun getSpanSize(position: Int): Int {
                                return when (binding.rvSongs.adapter?.getItemViewType(position)) {
                                    TYPE_HEADER -> 2
                                    TYPE_SONG_PLAYBACK -> 2
                                    else -> 1
                                }
                            }
                        }
                        binding.rvSongs.layoutManager = layoutManager
                        
                        val header = SongItem.Header("Random recent music", null)
                        val songBody = response.data.map { song ->
                            SongItem.SongBody(song)
                        }

                        val listHeader = mutableListOf<SongItem>()
                        response.data.forEach { song->
                            listHeader.add(SongItem.Header(song.title, null))
                            listHeader.add(SongItem.SongPlayback(song))
                        }
                        val songItems = listOf(header) + songBody + listHeader

                        binding.rvSongs.adapter = SongAdapter(songItems) {
                            playerViewModel.playSong(it)
                        }
                    }
                    result?.onFailure { exception ->
                        binding.progressBar.visibility = View.GONE
                        binding.tvMessage.visibility = View.VISIBLE
                        binding.tvMessage.text = exception.message
                    }
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.isLoadingRandomSongs.collect { isLoading ->
                    binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

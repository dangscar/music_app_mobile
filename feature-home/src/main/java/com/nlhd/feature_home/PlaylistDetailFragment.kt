package com.nlhd.feature_home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.paging.LoadState
import androidx.recyclerview.widget.LinearLayoutManager
import coil.load
import com.nlhd.feature_home.databinding.FragmentPlaylistDetailBinding

import com.nlhd.feature_player.viewmodels.PlayerViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class PlaylistDetailFragment : Fragment() {

    private var _binding: FragmentPlaylistDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PlaylistDetailViewModel by viewModels()
    private val playerViewModel: PlayerViewModel by activityViewModels()
    private lateinit var adapter: PlaylistSongsAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPlaylistDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val playlistId = arguments?.getString("playlistId") ?: return
        val title = arguments?.getString("title") ?: "Playlist"
        val cover = arguments?.getString("cover") ?: ""
        val owner = arguments?.getString("owner") ?: ""

        binding.tvTitle.text = title
        binding.tvOwner.text = owner
        binding.ivCover.load(cover)

        setupRecyclerView()
        setupListeners()
        observeViewModel(playlistId)
    }

    private fun setupRecyclerView() {
        adapter = PlaylistSongsAdapter { song ->
            playerViewModel.playSong(song)
        }
        binding.rvSongs.apply {
            layoutManager = LinearLayoutManager(context)
            this.adapter = this@PlaylistDetailFragment.adapter
        }
    }

    private fun setupListeners() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun observeViewModel(playlistId: String) {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.getSongsByPlaylist(playlistId).collectLatest {
                adapter.submitData(it)
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            adapter.loadStateFlow.collectLatest { loadStates ->
                binding.progressBar.isVisible = loadStates.refresh is LoadState.Loading
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

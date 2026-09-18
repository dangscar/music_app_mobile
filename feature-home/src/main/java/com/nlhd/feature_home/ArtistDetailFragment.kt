package com.nlhd.feature_home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import coil.load
import com.nlhd.feature_home.databinding.FragmentArtistDetailBinding

import com.nlhd.feature_player.viewmodels.PlayerViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ArtistDetailFragment : Fragment() {

    private var _binding: FragmentArtistDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ArtistDetailViewModel by viewModels()
    private val playerViewModel: PlayerViewModel by activityViewModels()
    private lateinit var popularSongsAdapter: PopularSongsAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentArtistDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val artistId = arguments?.getString("artistId") ?: return
        
        setupRecyclerView()
        setupListeners()
        observeViewModel()
        
        viewModel.getArtistDetail(artistId)
    }

    private fun setupRecyclerView() {
        popularSongsAdapter = PopularSongsAdapter(emptyList()) { song ->
            playerViewModel.playSong(song)
        }
        binding.rvPopularSongs.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = popularSongsAdapter
        }
    }

    private fun setupListeners() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
        
        binding.btnFollow.setOnClickListener {
            // Implementation for follow
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.artistDetail.collectLatest { artist ->
                        artist?.let {
                            binding.ivArtistAvatar.load(artist.avatar)
                            binding.collapsingToolbar.title = artist.name
                            popularSongsAdapter.updateSongs(artist.songs)
                        }
                    }
                }
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.isLoading.collectLatest { isLoading ->
                    binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
                    binding.dimOverlay.visibility = if (isLoading) View.VISIBLE else View.GONE
                }
            }
        }

        binding.collapsingToolbar.setCollapsedTitleTextColor(
            ContextCompat.getColor(requireContext(), R.color.white)
        )

        binding.collapsingToolbar.setExpandedTitleColor(
            ContextCompat.getColor(requireContext(), R.color.white)
        )
    }

    private fun formatMonthlyListeners(count: Long): String {
        return if (count >= 1_000_000) {
            String.format("%.1fM", count / 1_000_000.0)
        } else if (count >= 1_000) {
            String.format("%.1fK", count / 1_000.0)
        } else {
            count.toString()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

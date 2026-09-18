package com.nlhd.feature_home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.doOnLayout
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.nlhd.domain.models.HomeItem
import com.nlhd.domain.models.Playlist
import com.nlhd.domain.models.suggestion.SuggestResponse
import com.nlhd.feature_home.databinding.FragmentHomeAllBinding

import com.nlhd.feature_player.viewmodels.PlayerViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class HomeAllFragment : Fragment() {
    private var _binding: FragmentHomeAllBinding? = null
    private val binding get() = _binding!!

    // Use activityViewModels to share with parent HomeFragment
    private val viewModel: HomeViewModel by activityViewModels()
    private val playerViewModel: PlayerViewModel by activityViewModels()
    private lateinit var homeAdapter: HomeAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeAllBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setUpPaddingNavigationView()
        setupRecyclerView()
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
                                binding.rvHome.clipToPadding = false
                                binding.rvHome.updatePadding(bottom = navHeight + player.height)
                            } ?: binding.rvHome.updatePadding(bottom = navHeight)
                        } else {
                            binding.rvHome.clipToPadding = false
                            binding.rvHome.updatePadding(bottom = navHeight)
                        }
                    }
                }
            }
        }
    }

    private fun setupRecyclerView() {
        homeAdapter = HomeAdapter(
            items = emptyList(),
            onSongClick = { song ->
                playerViewModel.playSong(song)
            },
            onItemClick = { id, type ->
                // Navigation should probably be handled by parent or using findNavController
                val bundle = Bundle()
                val destinationId = when (type) {
                    HomeItem.ListType.ARTIST -> {
                        bundle.putString("artistId", id)
                        resources.getIdentifier("artistDetailFragment", "id", requireActivity().packageName)
                    }
                    HomeItem.ListType.PLAYLIST -> {
                        bundle.putString("albumId", id)
                        resources.getIdentifier("albumDetailFragment", "id", requireActivity().packageName)
                    }
                }
                // Use requireParentFragment() to find the NavController if using nested navigation, 
                // but since it's activity-level NavHost, findNavController() works.
                androidx.navigation.fragment.NavHostFragment.findNavController(this).navigate(destinationId, bundle)
            }
        )

        binding.rvHome.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = homeAdapter
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.suggestions.collectLatest { result ->
                        result?.onSuccess { response ->
                            updateHomeItems(response)
                        }?.onFailure { error ->
                            Toast.makeText(context, error.message, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                launch {
                    viewModel.isLoadingSuggestions.collectLatest { isLoading ->
                        binding.progressBar.isVisible = isLoading
                        binding.rvHome.isVisible = !isLoading
                    }
                }
            }
        }
    }

    private fun updateHomeItems(response: SuggestResponse) {
        val items = mutableListOf<HomeItem>()

        if (response.data.albums.isNotEmpty()) {
            items.add(HomeItem.Header("Albums for you"))
            val albumPlaylists = response.data.albums.map { album ->
                Playlist(
                    id = album._id,
                    title = album.title,
                    description = "Album • ${album.artistId.name}",
                    imageUrl = album.coverImage
                )
            }
            items.add(HomeItem.HorizontalList(albumPlaylists))
        }

        if (response.data.artists.isNotEmpty()) {
            items.add(HomeItem.Header("Popular artists"))
            val artistPlaylists = response.data.artists.map { artist ->
                Playlist(
                    id = artist._id,
                    title = artist.name,
                    description = "Artist",
                    imageUrl = artist.avatar
                )
            }
            items.add(HomeItem.HorizontalList(artistPlaylists, HomeItem.ListType.ARTIST))
        }

        if (response.data.songs.isNotEmpty()) {
            items.add(HomeItem.Header("Start listening", "Jump into a session based on your tastes"))
            response.data.songs.forEach { song ->
                items.add(HomeItem.SongRow(song))
            }
        }

        homeAdapter.updateItems(items)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

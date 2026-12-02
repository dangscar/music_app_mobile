package com.nlhd.feature_home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.doOnLayout
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.paging.LoadState
import androidx.recyclerview.widget.LinearLayoutManager
import com.nlhd.domain.models.HomeItem
import com.nlhd.feature_home.databinding.FragmentHomeAllBinding
import com.nlhd.feature_player.viewmodels.PlayerViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class HomeAllFragment : Fragment() {
    private var _binding: FragmentHomeAllBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by activityViewModels()
    private val playerViewModel: PlayerViewModel by activityViewModels()
    private lateinit var discoverAdapter: DiscoverPagingAdapter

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
        discoverAdapter = DiscoverPagingAdapter(
            onSongClick = { song ->
                playerViewModel.playSong(song)
            },
            onItemClick = { id, type ->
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
                if (destinationId != 0) {
                    androidx.navigation.fragment.NavHostFragment.findNavController(this).navigate(destinationId, bundle)
                }
            }
        )

        binding.rvHome.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = discoverAdapter.withLoadStateFooter(
                footer = SongLoadStateAdapter { discoverAdapter.retry() }
            )
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.discoverPagingData.collectLatest { pagingData ->
                        discoverAdapter.submitData(pagingData)
                    }
                }

                launch {
                    discoverAdapter.loadStateFlow.collectLatest { loadStates ->
                        binding.progressBar.isVisible = loadStates.refresh is LoadState.Loading
                        binding.rvHome.isVisible = loadStates.refresh !is LoadState.Loading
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

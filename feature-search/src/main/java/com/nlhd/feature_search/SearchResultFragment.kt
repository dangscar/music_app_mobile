package com.nlhd.feature_search

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.doOnLayout
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.paging.LoadState
import androidx.recyclerview.widget.LinearLayoutManager

import com.nlhd.feature_player.viewmodels.PlayerViewModel
import com.nlhd.feature_search.adapters.SearchLoadStateAdapter
import com.nlhd.feature_search.adapters.SearchResultAdapter
import com.nlhd.feature_search.databinding.FragmentSearchResultBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.getValue

@AndroidEntryPoint
class SearchResultFragment : Fragment() {

    private var _binding: FragmentSearchResultBinding? = null
    val binding get() = _binding!!

    private val viewModel: SearchResultViewModel by viewModels()
    private val playerViewModel: PlayerViewModel by activityViewModels()

    private lateinit var adapter: SearchResultAdapter
    private var currentQuery: String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchResultBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        currentQuery = arguments?.getString("query")
        setUpPadding()
        setupUI()
        observeViewModel()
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
                                binding.rvSearch.clipToPadding = false
                                binding.rvSearch.updatePadding(bottom = navHeight + player.height)
                            } ?: run {
                                binding.rvSearch.clipToPadding = false
                                binding.rvSearch.updatePadding(bottom = navHeight)
                            }
                        } else {
                            binding.rvSearch.clipToPadding = false
                            binding.rvSearch.updatePadding(bottom = navHeight)
                        }
                    }
                }
            }
        }
    }

    private fun setupUI() {
        adapter = SearchResultAdapter(
            onSongClick = { song ->
                playerViewModel.playSong(song)
            },
            onArtistClick = { artistId ->
                val bundle = Bundle().apply {
                    putString("artistId", artistId)
                }
                findNavController().navigate(R.id.artistDetailFragment, bundle)
            },
            onAlbumClick = { albumId ->
                val bundle = Bundle().apply {
                    putString("albumId", albumId)
                }
                findNavController().navigate(R.id.albumDetailFragment, bundle)
            }
        )
        binding.rvSearch.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = this@SearchResultFragment.adapter.withLoadStateFooter(
                footer = SearchLoadStateAdapter {
                    this@SearchResultFragment.adapter.retry()
                }
            )
        }

        binding.etSearch.setText(currentQuery)
        binding.ivClear.visibility = if (currentQuery.isNullOrEmpty()) View.GONE else View.VISIBLE

        binding.ivBack.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.ivClear.setOnClickListener {
            binding.etSearch.text?.clear()
            findNavController().navigateUp()
        }

        binding.etSearch.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun observeViewModel() {
        val query = currentQuery ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.search(query).collectLatest {
                adapter.submitData(it)
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            adapter.loadStateFlow.collectLatest { loadStates ->
                val refresh = loadStates.refresh

                // Full-screen ProgressBar + overlay (như phần trước bạn hỏi)
                binding.progressBar.isVisible = refresh is LoadState.Loading
                binding.dimOverlay.isVisible = refresh is LoadState.Loading

                // Error toàn màn hình (khi load lần đầu fail)
                if (refresh is LoadState.Error) {
                    binding.layoutError.isVisible = true
                    binding.tvErrorMessage.text = refresh.error.localizedMessage
                        ?: "Không thể tải kết quả tìm kiếm"
                    binding.btnRetryFullScreen.setOnClickListener {
                        adapter.retry()
                    }
                } else {
                    binding.layoutError.isVisible = false
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

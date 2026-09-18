package com.nlhd.feature_search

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

import com.nlhd.feature_player.viewmodels.PlayerViewModel
import com.nlhd.feature_search.adapters.SearchLoadStateAdapter
import com.nlhd.feature_search.adapters.TopicSongAdapter
import com.nlhd.feature_search.databinding.FragmentTopicDetailBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class TopicDetailFragment : Fragment() {

    private var _binding: FragmentTopicDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TopicDetailViewModel by viewModels()
    private val playerViewModel: PlayerViewModel by activityViewModels()
    private lateinit var adapter: TopicSongAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTopicDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val topicId = arguments?.getString("topicId") ?: return
        val topicName = arguments?.getString("topicName") ?: "Topic"

        binding.tvTopicTitle.text = topicName

        setupRecyclerView()
        setupListeners()
        observeViewModel(topicId)
    }

    private fun setupRecyclerView() {
        adapter = TopicSongAdapter { song ->
            playerViewModel.playSong(song)
        }
        binding.rvSongs.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = this@TopicDetailFragment.adapter.withLoadStateFooter(
                footer = SearchLoadStateAdapter { this@TopicDetailFragment.adapter.retry() }
            )
        }
    }

    private fun setupListeners() {
        binding.ivBack.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun observeViewModel(topicId: String) {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.getSongsByTopic(topicId).collectLatest {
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

package com.nlhd.feature_search

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.doOnLayout
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import androidx.navigation.fragment.findNavController
import com.nlhd.feature_search.adapters.CategoryAdapter
import com.nlhd.feature_search.adapters.DiscoverAdapter
import com.nlhd.feature_search.databinding.FragmentSearchBinding
import com.nlhd.feature_search.models.CategoryItem
import com.nlhd.feature_search.models.DiscoverItem
import com.nlhd.feature_player.viewmodels.PlayerViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SearchFragment : Fragment() {

    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SearchViewModel by viewModels()
    private val playerViewModel: PlayerViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setUpPaddingNavigationView()
        setupRecyclerViews()
        setupListeners()
        observeViewModel()
    }

    private fun setupListeners() {
        binding.cvSearch.setOnClickListener {
            findNavController().navigate(R.id.action_nav_search_to_searchDetailFragment)
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.topics.collectLatest { result ->
                result?.onSuccess { response ->
                    val categoryItems = response.topics.map { topic ->
                        CategoryItem(
                            id = topic._id,
                            title = topic.name,
                            imageUrl = topic.coverImage,
                            color = android.graphics.Color.parseColor(topic.color)
                        )
                    }
                    (binding.rvCategories.adapter as? CategoryAdapter)?.updateItems(categoryItems)
                }
            }
        }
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
                                binding.rvCategories.clipToPadding = false
                                binding.rvCategories.updatePadding(bottom = navHeight + player.height)
                            } ?: binding.rvCategories.updatePadding(bottom = navHeight)
                        } else {
                            binding.rvCategories.clipToPadding = false
                            binding.rvCategories.updatePadding(bottom = navHeight)
                        }
                    }
                }
            }
        }
    }

    private fun setupRecyclerViews() {
        val discoverItems = listOf(
            DiscoverItem("1", "https://picsum.photos/seed/1/300/450", "#krushfunk"),
            DiscoverItem("2", "https://picsum.photos/seed/2/300/450", "#phonk"),
            DiscoverItem("3", "https://picsum.photos/seed/3/300/450", "#french"),
            DiscoverItem("4", "https://picsum.photos/seed/4/300/450", "#drift")
        )
        binding.rvDiscover.adapter = DiscoverAdapter(discoverItems)

        binding.rvCategories.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvCategories.adapter = CategoryAdapter(emptyList()) { category ->
            val bundle = Bundle().apply {
                putString("topicId", category.id)
                putString("topicName", category.title)
            }
            findNavController().navigate(R.id.topicDetailFragment, bundle)
        }
        binding.rvCategories.isNestedScrollingEnabled = false
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

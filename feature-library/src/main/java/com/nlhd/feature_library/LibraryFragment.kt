package com.nlhd.feature_library

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.core.view.doOnLayout
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.paging.LoadState
import coil.load
import com.nlhd.feature_library.adapter.LibraryAdapter
import com.nlhd.feature_library.adapter.LibraryItem
import com.nlhd.feature_library.adapter.StaticLibraryAdapter
import com.nlhd.feature_library.databinding.FragmentLibraryBinding
import com.nlhd.feature_player.viewmodels.PlayerViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class LibraryFragment : Fragment() {

    private var _binding: FragmentLibraryBinding? = null
    private val binding get() = _binding!!

    private val viewModel: LibraryViewModel by viewModels()
    private val playerViewModel: PlayerViewModel by activityViewModels()
    
    private lateinit var libraryAdapter: LibraryAdapter
    private lateinit var staticAdapter: StaticLibraryAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLibraryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setUpPadding()
        setupRecyclerView()
        setupListeners()
        observeViewModel()
        observeProfile()
    }

    private fun setUpPadding() {
        val bottomNav = requireActivity().findViewById<View>(resources.getIdentifier("bottomNav", "id", requireActivity().packageName))
        val minPlayer = requireActivity().findViewById<View>(resources.getIdentifier("clMiniPlayer", "id", requireActivity().packageName))
        
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                playerViewModel.currentSong.collectLatest { song ->
                    bottomNav?.doOnLayout { nav ->
                        val navHeight = nav.height
                        if (song != null) {
                            minPlayer?.doOnLayout { player ->
                                binding.rvLibrary.clipToPadding = false
                                binding.rvLibrary.updatePadding(bottom = navHeight + player.height)
                            } ?: binding.rvLibrary.updatePadding(bottom = navHeight)
                        } else {
                            binding.rvLibrary.clipToPadding = false
                            binding.rvLibrary.updatePadding(bottom = navHeight)
                        }
                    }
                }
            }
        }
    }

    private fun setupListeners() {
        binding.ivAdd.setOnClickListener {
            findNavController().navigate(R.id.action_nav_library_to_createPlaylistFragment)
        }
        binding.ivAvatarUser.setOnClickListener {
            val drawerLayout = requireActivity().findViewById<androidx.drawerlayout.widget.DrawerLayout>(
                resources.getIdentifier("drawerLayout", "id", requireActivity().packageName)
            )
            drawerLayout?.openDrawer(androidx.core.view.GravityCompat.START)
        }
    }

    private fun setupRecyclerView() {
        if (!::libraryAdapter.isInitialized) {
            libraryAdapter = LibraryAdapter { item ->
                if (item.isLikedSongs) {
                    findNavController().navigate(R.id.action_nav_library_to_likedSongsFragment)
                } else {
                    val bundle = Bundle().apply {
                        putString("playlistId", item.id)
                        putString("title", item.title)
                        putString("cover", item.cover)
                        putString("owner", item.owner)
                    }
                    findNavController().navigate(R.id.playlistDetailFragment, bundle)
                }
            }
        }

//        if (!::staticAdapter.isInitialized) {
//            val staticActions = listOf(
//                LibraryItem.Action("Add artists", R.drawable.ic_create),
//                LibraryItem.Action("Add podcasts", R.drawable.ic_create),
//                LibraryItem.Action("Add events and venues", R.drawable.ic_create),
//                LibraryItem.Action("Import your music", R.drawable.ic_import, false)
//            )
//            staticAdapter = StaticLibraryAdapter(staticActions)
//        }
//
//        val concatAdapter = ConcatAdapter(libraryAdapter, staticAdapter)
        
        binding.rvLibrary.layoutManager = LinearLayoutManager(requireContext())
        binding.rvLibrary.adapter = libraryAdapter
    }

    private fun observeViewModel() {
        libraryAdapter.addLoadStateListener { loadState ->
            binding.progressBar.isVisible = loadState.refresh is LoadState.Loading
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.pagingDataFlow.collectLatest { pagingData ->
                libraryAdapter.submitData(pagingData)
            }
        }
    }

    private fun observeProfile() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.profile.collectLatest { userResponse ->
                userResponse?.data?.let { user ->
                    binding.ivAvatarUser.load(user.avatar) {
                        placeholder(R.drawable.ic_logo_placeholder)
                        error(R.drawable.ic_logo_placeholder)
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

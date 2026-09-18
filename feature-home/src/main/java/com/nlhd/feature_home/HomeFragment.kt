package com.nlhd.feature_home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.doOnLayout
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import coil.load
import com.nlhd.feature_home.databinding.FragmentHomeBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        //setUpPaddingNavigationView()
        setupListeners()
        observeProfile()
        
        // Load default fragment
        if (savedInstanceState == null) {
            switchFragment(FilterType.ALL)
        }
    }

    private fun setupListeners() {
        binding.ivUserAvatar.setOnClickListener {
            val drawerLayout = requireActivity().findViewById<androidx.drawerlayout.widget.DrawerLayout>(
                resources.getIdentifier("drawerLayout", "id", requireActivity().packageName)
            )
            drawerLayout?.openDrawer(androidx.core.view.GravityCompat.START)
        }

        binding.tvFilterAll.setOnClickListener {
            switchFragment(FilterType.ALL)
        }

        binding.tvFilterMusic.setOnClickListener {
            switchFragment(FilterType.MUSIC)
        }

        binding.tvFilterPodcasts.setOnClickListener {
            switchFragment(FilterType.PODCASTS)
        }
    }

    private fun switchFragment(type: FilterType) {
        val transaction = childFragmentManager.beginTransaction()
        
        // Hide all existing fragments
        childFragmentManager.fragments.forEach {
            transaction.hide(it)
        }

        val tag = type.name
        var fragment = childFragmentManager.findFragmentByTag(tag)

        if (fragment == null) {
            fragment = when (type) {
                FilterType.ALL -> HomeAllFragment()
                FilterType.MUSIC -> HomeMusicFragment()
                FilterType.PODCASTS -> HomePodcastsFragment()
            }
            transaction.add(R.id.child_nav_host, fragment, tag)
        } else {
            transaction.show(fragment)
        }
        
        transaction.commit()
        updateFilterUI(type)
    }

    private fun updateFilterUI(selectedType: FilterType) {
        val greenColor = ContextCompat.getColor(requireContext(), R.color.spotify_green)
        val blackColor = ContextCompat.getColor(requireContext(), R.color.black)
        val whiteColor = ContextCompat.getColor(requireContext(), R.color.white)

        // All
        binding.tvFilterAll.backgroundTintList = if (selectedType == FilterType.ALL) 
            android.content.res.ColorStateList.valueOf(greenColor) else null
        binding.tvFilterAll.setTextColor(if (selectedType == FilterType.ALL) blackColor else whiteColor)

        // Music
        binding.tvFilterMusic.backgroundTintList = if (selectedType == FilterType.MUSIC) 
            android.content.res.ColorStateList.valueOf(greenColor) else null
        binding.tvFilterMusic.setTextColor(if (selectedType == FilterType.MUSIC) blackColor else whiteColor)

        // Podcasts
        binding.tvFilterPodcasts.backgroundTintList = if (selectedType == FilterType.PODCASTS) 
            android.content.res.ColorStateList.valueOf(greenColor) else null
        binding.tvFilterPodcasts.setTextColor(if (selectedType == FilterType.PODCASTS) blackColor else whiteColor)
    }

    private fun setUpPaddingNavigationView() {
        val bottomNav = requireActivity().findViewById<View>(resources.getIdentifier("bottomNav", "id", requireActivity().packageName))
        bottomNav?.doOnLayout {
            binding.childNavHost.clipToPadding = false
            binding.childNavHost.updatePadding(bottom = it.height)
        }
    }

    private fun observeProfile() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.profile.collectLatest { userResponse ->
                    userResponse?.data?.let { user ->
                        binding.ivUserAvatar.load(user.avatar) {
                            placeholder(R.drawable.ic_logo_placeholder)
                            error(R.drawable.ic_logo_placeholder)
                        }
                    }
                }
            }
        }
    }

    private enum class FilterType {
        ALL, MUSIC, PODCASTS
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

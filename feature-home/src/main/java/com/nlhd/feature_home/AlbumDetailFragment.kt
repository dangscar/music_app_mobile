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
import com.nlhd.feature_home.databinding.FragmentAlbumDetailBinding

import com.nlhd.feature_player.viewmodels.PlayerViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@AndroidEntryPoint
class AlbumDetailFragment : Fragment() {

    private var _binding: FragmentAlbumDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AlbumDetailViewModel by viewModels()
    private val playerViewModel: PlayerViewModel by activityViewModels()
    private lateinit var songsAdapter: AlbumSongsAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAlbumDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val albumId = arguments?.getString("albumId") ?: return

        setupRecyclerView()
        setupListeners()
        observeViewModel()

        viewModel.getAlbumDetail(albumId)
    }

    private fun setupRecyclerView() {
        songsAdapter = AlbumSongsAdapter(emptyList()) { song ->
            playerViewModel.playSong(song)
        }
        binding.rvAlbumSongs.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = songsAdapter
        }
    }

    private fun setupListeners() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.albumDetail.collectLatest { result ->
                    result?.onSuccess { response ->
                        val album = response.data
                        binding.ivAlbumCover.load(album.coverImage)
                        binding.tvAlbumTitle.text = album.title
                        binding.collapsingToolbar.title = album.title
                        binding.ivArtistAvatar.visibility = View.VISIBLE
                        binding.ivArtistAvatar.load(album.artistId.avatar)
                        binding.tvArtistName.text = album.artistId.name
                        binding.tvAlbumInfo.text = "Album • ${formatDate(album.releaseDate)}"

                        songsAdapter.updateSongs(album.songs)
                    }?.onFailure { error ->
                        Toast.makeText(context, error.message, Toast.LENGTH_SHORT).show()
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
            ContextCompat.getColor(requireContext(), R.color.transparent)
        )

    }

    private fun formatDate(dateStr: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
            inputFormat.timeZone = TimeZone.getTimeZone("UTC")
            val outputFormat = SimpleDateFormat("yyyy", Locale.US)
            val date = inputFormat.parse(dateStr)
            outputFormat.format(date!!)
        } catch (e: Exception) {
            dateStr
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

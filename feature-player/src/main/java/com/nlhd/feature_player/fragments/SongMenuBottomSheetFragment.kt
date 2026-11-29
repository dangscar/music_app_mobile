package com.nlhd.feature_player.fragments

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import coil.load
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.nlhd.feature_player.R
import com.nlhd.feature_player.databinding.FragmentSongMenuBottomSheetBinding
import com.nlhd.feature_player.viewmodels.PlayerViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SongMenuBottomSheetFragment : BottomSheetDialogFragment() {

    private var _binding: FragmentSongMenuBottomSheetBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PlayerViewModel by activityViewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.CustomBottomSheetDialogTheme)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSongMenuBottomSheetBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupListeners()
        observeViewModel()
    }

    private fun setupListeners() {
        binding.llLike.setOnClickListener {
            viewModel.toggleFavorite()
        }

        binding.llGoToQueue.setOnClickListener {
            dismiss()
            val queueBottomSheet = QueueBottomSheetFragment()
            queueBottomSheet.show(parentFragmentManager, "QueueBottomSheet")
        }

        binding.llAddToQueue.setOnClickListener {
            viewModel.currentSong.value?.let {
                viewModel.addSongsToQueue(listOf(it))
            }
            dismiss()
        }

        // Add other listeners as needed, many are placeholders for now
        binding.llShare.setOnClickListener { dismiss() }
        binding.llAddToPlaylist.setOnClickListener { dismiss() }
        binding.llHide.setOnClickListener { dismiss() }
        binding.llGoToAlbum.setOnClickListener { dismiss() }
        binding.llGoToArtists.setOnClickListener { dismiss() }
        binding.llStartJam.setOnClickListener { dismiss() }
        binding.llExclude.setOnClickListener { dismiss() }
        binding.llSleepTimer.setOnClickListener { dismiss() }
        binding.llSongRadio.setOnClickListener { dismiss() }
        binding.llCredits.setOnClickListener { dismiss() }
        binding.llShowCode.setOnClickListener { dismiss() }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.currentSong.collectLatest { song ->
                song?.let {
                    binding.tvSongTitle.text = it.title
                    binding.tvArtistName.text = it.artistIds.joinToString(", ") { artist -> artist.name }
                    binding.ivSongCover.load(it.coverImage)
                    
                    if (it.isFavorite) {
                        binding.ivLikeIcon.setImageResource(R.drawable.ic_checked)
                        binding.ivLikeIcon.setColorFilter(Color.TRANSPARENT)
                        binding.tvLikeText.text = getString(R.string.remove_from_liked_songs)
                    } else {
                        binding.ivLikeIcon.setImageResource(R.drawable.ic_add)
                        binding.ivLikeIcon.setColorFilter(Color.WHITE)
                        binding.tvLikeText.text = getString(R.string.add_to_liked_songs)
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        val dialog = dialog as? BottomSheetDialog ?: return
        val bottomSheet = dialog.findViewById<FrameLayout>(com.google.android.material.R.id.design_bottom_sheet) ?: return
        
        // Ensure it's not full screen unless needed, but Spotify's menu usually is draggable
        val behavior = BottomSheetBehavior.from(bottomSheet)
        behavior.state = BottomSheetBehavior.STATE_EXPANDED
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

package com.nlhd.feature_player.fragments

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.TimeBar
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.nlhd.feature_player.R
import com.nlhd.feature_player.adapter.LyricsAdapter
import com.nlhd.feature_player.databinding.FragmentLyricsBottomSheetBinding
import com.nlhd.feature_player.utils.LrcParser
import com.nlhd.feature_player.utils.LyricLine
import com.nlhd.feature_player.viewmodels.PlayerViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class LyricsBottomSheetFragment : BottomSheetDialogFragment() {

    private var _binding: FragmentLyricsBottomSheetBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PlayerViewModel by activityViewModels()
    private lateinit var adapter: LyricsAdapter

    private var lyricLines: List<LyricLine> = emptyList()
    private var behavior: BottomSheetBehavior<*>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.CustomBottomSheetDialogTheme)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLyricsBottomSheetBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ViewCompat.setOnApplyWindowInsetsListener(binding.clRoot) { _, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.clRoot.setPadding(
                binding.clRoot.paddingLeft,
                systemBars.top + 16,
                binding.clRoot.paddingRight,
                systemBars.bottom + 16
            )
            insets
        }

        setupRecyclerView()
        setupListeners()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        adapter = LyricsAdapter { line ->
            viewModel.seekTo(line.timeMs)
        }
        binding.rvLyrics.layoutManager = LinearLayoutManager(requireContext())
        binding.rvLyrics.adapter = adapter
    }

    @OptIn(UnstableApi::class)
    private fun setupListeners() {
        binding.ivClose.setOnClickListener {
            dismiss()
        }

        binding.ivPlayPause.setOnClickListener {
            viewModel.togglePlayPause()
        }

        binding.timeBar.addListener(object : TimeBar.OnScrubListener {
            override fun onScrubStart(timeBar: TimeBar, position: Long) {}

            override fun onScrubMove(timeBar: TimeBar, position: Long) {
                binding.tvCurrentTime.text = formatTime(position)
            }

            override fun onScrubStop(timeBar: TimeBar, position: Long, canceled: Boolean) {
                if (!canceled) {
                    viewModel.seekTo(position)
                }
            }
        })
    }

    @OptIn(UnstableApi::class)
    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.currentSong.collectLatest { song ->
                song?.let { s ->
                    binding.tvSongTitle.text = s.title
                    binding.tvArtistName.text = s.artistIds.joinToString(", ") { it.name }

                    val bgColor = try {
                        Color.parseColor(s.backgroundColor ?: "#121212")
                    } catch (_: Exception) {
                        Color.parseColor("#121212")
                    }
                    binding.clRoot.setBackgroundColor(bgColor)

                    lifecycleScope.launch {
                        lyricLines = LrcParser.fetchAndParse(s.subtitleUrl, s.lyrics)
                        adapter.submitList(lyricLines)
                    }
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.isPlaying.collectLatest { isPlaying ->
                if (isPlaying) {
                    binding.ivPlayPause.setImageResource(R.drawable.ic_pause)
                } else {
                    binding.ivPlayPause.setImageResource(R.drawable.ic_play)
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.progress.collectLatest { progress ->
                binding.timeBar.setPosition(progress)
                binding.tvCurrentTime.text = formatTime(progress)
                updateActiveLyric(progress)
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.duration.collectLatest { duration ->
                binding.timeBar.setDuration(duration)
                binding.tvTotalTime.text = formatTime(duration)
            }
        }
    }

    private fun updateActiveLyric(progressMs: Long) {
        if (lyricLines.isEmpty()) return

        var activeIndex = -1
        for (i in lyricLines.indices) {
            val line = lyricLines[i]
            val nextTime = if (i + 1 < lyricLines.size) lyricLines[i + 1].timeMs else Long.MAX_VALUE
            if (progressMs >= line.timeMs && progressMs < nextTime) {
                activeIndex = i
                break
            }
        }

        if (activeIndex != -1 && adapter.setActiveIndex(activeIndex)) {
            val layoutManager = binding.rvLyrics.layoutManager as? LinearLayoutManager
            val offset = (binding.rvLyrics.height / 3)
            layoutManager?.scrollToPositionWithOffset(activeIndex, offset)
        }
    }

    private fun formatTime(ms: Long): String {
        val totalSeconds = ms / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format("%d:%02d", minutes, seconds)
    }

    override fun onStart() {
        super.onStart()

        val dialog = dialog as? BottomSheetDialog ?: return
        val window = dialog.window ?: return

        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT

        val bottomSheet = dialog.findViewById<FrameLayout>(
            com.google.android.material.R.id.design_bottom_sheet
        ) ?: return

        bottomSheet.layoutParams.height = ViewGroup.LayoutParams.MATCH_PARENT

        val behavior = BottomSheetBehavior.from(bottomSheet)
        this.behavior = behavior
        behavior.apply {
            state = BottomSheetBehavior.STATE_EXPANDED
            skipCollapsed = true
            isFitToContents = false
            expandedOffset = 0
            isHideable = true
        }

        val container = dialog.findViewById<View>(
            com.google.android.material.R.id.container
        )
        container?.fitsSystemWindows = false
        ViewCompat.setOnApplyWindowInsetsListener(container!!) { _, insets -> insets }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun dismiss() {
        if (behavior?.state == BottomSheetBehavior.STATE_HIDDEN) {
            super.dismiss()
        } else {
            behavior?.state = BottomSheetBehavior.STATE_HIDDEN
        }
    }
}

package com.nlhd.feature_player.fragments

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.OverScroller
import androidx.annotation.OptIn
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.doOnLayout
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.TimeBar
import androidx.recyclerview.widget.LinearLayoutManager
import coil.load
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.nlhd.feature_player.R
import com.nlhd.feature_player.adapter.RandomSongAdapter
import com.nlhd.feature_player.databinding.FragmentPlayerBottomSheetBinding
import com.nlhd.feature_player.viewmodels.PlayerBottomSheetViewModel
import com.nlhd.feature_player.viewmodels.PlayerViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class PlayerBottomSheetFragment : BottomSheetDialogFragment() {

    private var _binding: FragmentPlayerBottomSheetBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PlayerViewModel by activityViewModels()
    private val playerBottomSheetViewModel: PlayerBottomSheetViewModel by viewModels()

    private val adapter = RandomSongAdapter(emptyList())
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
        _binding = FragmentPlayerBottomSheetBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ViewCompat.setOnApplyWindowInsetsListener(binding.clContent) { _, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.topGuideline.setGuidelineBegin(systemBars.top + 24.toPx())
            insets
        }

        setupListeners()
        observeViewModel()

        view.doOnLayout {
            try {
                val bottomSheet = dialog?.findViewById<View>(
                    com.google.android.material.R.id.design_bottom_sheet
                ) ?: return@doOnLayout

                val behavior = BottomSheetBehavior.from(bottomSheet)
                this@PlayerBottomSheetFragment.behavior = behavior

                val dragHelperField = BottomSheetBehavior::class.java.getDeclaredField("viewDragHelper")
                dragHelperField.isAccessible = true
                val dragHelper = dragHelperField.get(behavior) ?: return@doOnLayout

                // Lấy mScroller và replace bằng custom OverScroller
                val scrollerField = dragHelper.javaClass.getDeclaredField("mScroller")
                scrollerField.isAccessible = true

                // Custom OverScroller với duration nhân 4 để chậm hơn 4 lần
                val customScroller = object : OverScroller(requireContext()) {
                    override fun startScroll(startX: Int, startY: Int, dx: Int, dy: Int, duration: Int) {
                        super.startScroll(startX, startY, dx, dy, (duration/1.75f).toInt())
                    }
                }

                scrollerField.set(dragHelper, customScroller)

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        playerBottomSheetViewModel.getRandomSong()
        binding.rvExplore.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.rvExplore.adapter = adapter
    }

    @OptIn(UnstableApi::class)
    private fun updateVideoPlayer(backgroundColorStr: String?, url: String?) {
        viewModel.setupVideoPlayer(url)

        val mainColor = try {
            Color.parseColor(backgroundColorStr ?: "#121212")
        } catch (_: Exception) {
            Color.parseColor("#121212")
        }
        val darkColor = Color.parseColor("#121212")

        if (url.isNullOrEmpty()) {
            binding.playerView.player = null
            binding.playerView.isVisible = false
            binding.cvCover.isVisible = true
            binding.ivSongCover.isVisible = false

            val gradientDrawable = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(mainColor, darkColor)
            )
            binding.vTopBackground.background = gradientDrawable
            binding.nsvMain.setBackgroundColor(darkColor)
            binding.cvLyrics.setCardBackgroundColor(mainColor)
            return
        }

        binding.playerView.isVisible = true
        binding.cvCover.visibility = View.INVISIBLE
        binding.ivSongCover.visibility = View.VISIBLE
        binding.playerView.player = viewModel.videoPlayer

        val videoGradientDrawable = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(Color.TRANSPARENT, Color.TRANSPARENT, darkColor)
        )
        binding.vTopBackground.background = videoGradientDrawable
        binding.nsvMain.setBackgroundColor(darkColor)
        binding.cvLyrics.setCardBackgroundColor(mainColor)
    }

    private fun Int.toPx(): Int = (this * resources.displayMetrics.density).toInt()

    override fun onStart() {
        super.onStart()

        val dialog = dialog as? BottomSheetDialog ?: return
        val window = dialog.window ?: return

        // Cho phép tràn vào thanh hệ thống
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT

        val bottomSheet = dialog.findViewById<FrameLayout>(
            com.google.android.material.R.id.design_bottom_sheet
        ) ?: return

        // Ép BottomSheet chiếm toàn màn hình
        bottomSheet.layoutParams.height = ViewGroup.LayoutParams.MATCH_PARENT

        val behavior = BottomSheetBehavior.from(bottomSheet)
        this.behavior = behavior
        behavior.apply {
            state = BottomSheetBehavior.STATE_EXPANDED
            skipCollapsed = true
            isFitToContents = false
            expandedOffset = 0
            isHideable = true
            
            addBottomSheetCallback(object : BottomSheetBehavior.BottomSheetCallback() {
                override fun onStateChanged(bottomSheet: View, newState: Int) {
                    if (newState == BottomSheetBehavior.STATE_HIDDEN) {
                        super@PlayerBottomSheetFragment.dismiss()
                    }
                }

                override fun onSlide(bottomSheet: View, slideOffset: Float) {}
            })
        }

        // Tắt fitsSystemWindows của container để không bị chèn ép
        val container = dialog.findViewById<View>(
            com.google.android.material.R.id.container
        )
        container?.fitsSystemWindows = false
        ViewCompat.setOnApplyWindowInsetsListener(container!!) { _, insets -> insets }
    }

    private fun setupListeners() {
        binding.ivClose.setOnClickListener {
            dismiss()
        }

        binding.ivPlayPause.setOnClickListener {
            viewModel.togglePlayPause()
        }

        binding.ivShuffle.setOnClickListener {
            viewModel.toggleShuffleMode()
        }

        binding.ivRepeat.setOnClickListener {
            viewModel.toggleRepeatMode()
        }

        binding.ivLike.setOnClickListener {
            viewModel.toggleFavorite()
        }

        binding.ivNext.setOnClickListener {
            viewModel.skipToNext()
        }

        binding.ivPrev.setOnClickListener {
            viewModel.skipToPrevious()
        }

        binding.ivListWait.setOnClickListener {
            val queueBottomSheet = QueueBottomSheetFragment()
            queueBottomSheet.show(childFragmentManager, "QueueBottomSheet")
        }

        binding.ivMenu.setOnClickListener {
            val songMenuBottomSheet = SongMenuBottomSheetFragment()
            songMenuBottomSheet.show(childFragmentManager, "SongMenuBottomSheet")
        }

        binding.cvLyrics.setOnClickListener {
            val lyricsBottomSheet = LyricsBottomSheetFragment()
            lyricsBottomSheet.show(childFragmentManager, "LyricsBottomSheet")
        }

        binding.timeBar.addListener(object : TimeBar.OnScrubListener {

            override fun onScrubStart(timeBar: TimeBar, position: Long) {}

            override fun onScrubMove(
                timeBar: TimeBar,
                position: Long
            ) {
                binding.tvCurrentTime.text = formatTime(position)
            }

            override fun onScrubStop(
                timeBar: TimeBar,
                position: Long,
                canceled: Boolean
            ) {
                if (!canceled) {
                    viewModel.seekTo(position)
                }
            }
        })
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.currentSong.collectLatest { song ->
                song?.let {
                    binding.tvSongTitle.text = it.title
                    binding.tvArtistName.text = it.artistIds.joinToString(", ") { artist -> artist.name }
                    binding.ivBigCover.load(it.coverImage)
                    binding.tvLyrics.text = it.lyrics
                    binding.ivArtistCover.load(it.artistIds[0].avatar)
                    binding.tvArtistCardName.text = it.artistIds[0].name
                    binding.tvExploreTitle.text = "Explore ${it.artistIds[0].name}"
                    binding.ivSongCover.load(it.coverImage)
                    updateVideoPlayer(it.backgroundColor, it.videoUrl)
                    binding.ivLike.setImageResource(if (it.isFavorite) R.drawable.ic_checked else R.drawable.ic_add)
                    if (!it.isFavorite) {
                        binding.ivLike.setColorFilter(Color.WHITE)
                    } else {
                        binding.ivLike.setColorFilter(Color.TRANSPARENT)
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
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.duration.collectLatest { duration ->
                binding.timeBar.setDuration(duration)
                binding.tvTotalTime.text = formatTime(duration)
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.repeatMode.collectLatest { mode ->
                when (mode) {
                    Player.REPEAT_MODE_OFF -> {
                        binding.ivRepeat.setImageResource(R.drawable.repeat)
                        binding.ivRepeat.setColorFilter(Color.GRAY)
                    }
                    Player.REPEAT_MODE_ALL -> {
                        binding.ivRepeat.setImageResource(R.drawable.repeat)
                        binding.ivRepeat.setColorFilter(Color.parseColor("#1DB954")) // Spotify Green
                    }
                    Player.REPEAT_MODE_ONE -> {
                        binding.ivRepeat.setImageResource(R.drawable.repeat_one)
                        binding.ivRepeat.setColorFilter(Color.parseColor("#1DB954"))
                    }
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.shuffleModeEnabled.collectLatest { isEnabled ->
                binding.ivShuffle.setColorFilter(
                    if (isEnabled) Color.parseColor("#1DB954") else Color.WHITE
                )
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.hasNext.collectLatest { hasNext ->
                binding.ivNext.alpha = if (hasNext) 1.0f else 0.3f
                binding.ivNext.isEnabled = hasNext
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.hasPrevious.collectLatest { hasPrev ->
                binding.ivPrev.alpha = if (hasPrev) 1.0f else 0.3f
                binding.ivPrev.isEnabled = hasPrev
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            playerBottomSheetViewModel.songs.collectLatest { songs ->
                adapter.updateSongs(songs)
                if (songs.isNotEmpty()) {
                    viewModel.addSongsToQueue(songs)
                }
            }
        }
    }

    private fun formatTime(ms: Long): String {
        val totalSeconds = ms / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format("%d:%02d", minutes, seconds)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.playerView.player = null
        _binding = null
    }

    override fun dismiss() {
        if (behavior?.state == BottomSheetBehavior.STATE_HIDDEN) {
            super.dismiss()
        } else {
            behavior?.state = BottomSheetBehavior.STATE_HIDDEN
        }
    }

    override fun dismissAllowingStateLoss() {
        if (behavior?.state == BottomSheetBehavior.STATE_HIDDEN) {
            super.dismissAllowingStateLoss()
        } else {
            behavior?.state = BottomSheetBehavior.STATE_HIDDEN
        }
    }
}

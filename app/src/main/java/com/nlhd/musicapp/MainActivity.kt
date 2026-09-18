package com.nlhd.musicapp

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.media3.common.util.UnstableApi
import androidx.media3.common.Player
import android.graphics.Color
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import coil.load
import androidx.appcompat.app.AlertDialog
import com.google.android.material.snackbar.Snackbar
import com.nlhd.domain.models.songs.Song
import com.nlhd.musicapp.databinding.ActivityMainBinding
import com.nlhd.feature_player.fragments.PlayerBottomSheetFragment
import com.nlhd.feature_player.viewmodels.PlayerViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val playerViewModel: PlayerViewModel by viewModels()
    private val mainViewModel: MainViewModel by viewModels()

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        // Handle permission result if needed
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupInsets()
        setupNavigation()
        setupMiniPlayer()
        observePlayer()
        observeSession()
        observeProfile()
        setupDrawerListeners()
        setupDrawerSlideEffect()
        requestNotificationPermission()
    }

    private fun setupDrawerSlideEffect() {
        binding.drawerLayout.addDrawerListener(object : androidx.drawerlayout.widget.DrawerLayout.DrawerListener {
            override fun onDrawerSlide(drawerView: View, slideOffset: Float) {
                val slideX = drawerView.width * slideOffset
                binding.main.translationX = slideX
            }

            override fun onDrawerOpened(drawerView: View) {}
            override fun onDrawerClosed(drawerView: View) {}
            override fun onDrawerStateChanged(newState: Int) {}
        })
    }

    fun openDrawer() {
        binding.drawerLayout.openDrawer(GravityCompat.START)
    }

    private fun setupDrawerListeners() {
        binding.navDrawer.llProfile.setOnClickListener {
            val navHostFragment = supportFragmentManager
                .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
            navHostFragment.navController.navigate(R.id.profileFragment)
            binding.drawerLayout.closeDrawers()
        }
        
        binding.navDrawer.llAddAccount.setOnClickListener {
            Snackbar.make(binding.root, "Add account clicked", Snackbar.LENGTH_SHORT).show()
            binding.drawerLayout.closeDrawers()
        }
        
        binding.navDrawer.llStats.setOnClickListener {
            Snackbar.make(binding.root, "Stats clicked", Snackbar.LENGTH_SHORT).show()
            binding.drawerLayout.closeDrawers()
        }

        binding.navDrawer.llRecents.setOnClickListener {
            val navHostFragment = supportFragmentManager
                .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
            navHostFragment.navController.navigate(R.id.listeningHistoryFragment)
            binding.drawerLayout.closeDrawers()
        }

        binding.navDrawer.llUpdates.setOnClickListener {
            val navHostFragment = supportFragmentManager
                .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
            navHostFragment.navController.navigate(R.id.updatesFragment)
            binding.drawerLayout.closeDrawers()
        }

        binding.navDrawer.llSettings.setOnClickListener {
            val navHostFragment = supportFragmentManager
                .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
            navHostFragment.navController.navigate(R.id.settingsFragment)
            binding.drawerLayout.closeDrawers()
        }
    }

    private fun observeProfile() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mainViewModel.sessionStatus.collectLatest { result ->
                    result?.onSuccess { response ->
                        val user = response.data
                        binding.navDrawer.tvDrawerUsername.text = user.username
                        binding.navDrawer.ivDrawerAvatar.load(user.avatar) {
                            placeholder(R.drawable.ic_logo_placeholder)
                            error(R.drawable.ic_logo_placeholder)
                        }
                    }
                }
            }
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permission = Manifest.permission.POST_NOTIFICATIONS
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(permission)
            }
        }
    }

    private fun setupInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        ViewCompat.setOnApplyWindowInsetsListener(binding.bottomNav) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(0, 0, 0, systemBars.bottom)
            insets
        }
    }

    private fun setupNavigation() {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        binding.bottomNav.setupWithNavController(navController)
    }

    private fun setupMiniPlayer() {
        binding.clMiniPlayer.setOnClickListener {
            val playerBottomSheet = PlayerBottomSheetFragment()
            playerBottomSheet.show(supportFragmentManager, playerBottomSheet.tag)
        }

        binding.ivPlayPause.setOnClickListener {
            playerViewModel.togglePlayPause()
        }

        binding.ivShuffle.setOnClickListener {
            playerViewModel.toggleShuffleMode()
        }

        binding.ivRepeat.setOnClickListener {
            playerViewModel.toggleRepeatMode()
        }
    }

    private fun observeSession() {
        mainViewModel.checkSession()
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mainViewModel.sessionStatus.collectLatest { result ->
                    result?.onFailure { _ ->
                        showSessionExpiredDialog()
                    }
                }
            }
        }
    }

    private fun showSessionExpiredDialog() {
        AlertDialog.Builder(this)
            .setTitle("Phiên đăng nhập hết hạn")
            .setMessage("Phiên đăng nhập của bạn đã hết hạn hoặc không hợp lệ. Vui lòng đăng nhập lại để tiếp tục.")
            .setPositiveButton("Đăng nhập") { _, _ ->
                navigateToLogin()
            }
            .setCancelable(false)
            .show()
    }

    private fun navigateToLogin() {
        try {
            val intent = Intent(this, Class.forName("com.nlhd.feature_auth.IntroActivity"))
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        } catch (e: Exception) {
            Log.e("MainActivity", "Failed to navigate to IntroActivity", e)
        }
    }

    @androidx.annotation.OptIn(UnstableApi::class)
    private fun observePlayer() {
        lifecycleScope.launch {
            playerViewModel.currentSong.collectLatest { song ->
                if (song != null) {
                    binding.clMiniPlayer.visibility = View.VISIBLE
                    binding.tvMiniPlayerTitle.text = song.title
                    binding.tvMiniPlayerArtist.text = song.artistIds.joinToString(", ") { it.name }
                    binding.ivSongCover.load(song.coverImage)
                } else {
                    binding.clMiniPlayer.visibility = View.GONE
                }
            }
        }

        lifecycleScope.launch {
            playerViewModel.isPlaying.collectLatest { isPlaying ->
                if (isPlaying) {
                    binding.ivPlayPause.setImageResource(R.drawable.ic_pause)
                } else {
                    binding.ivPlayPause.setImageResource(R.drawable.ic_play)
                }
            }
        }

        lifecycleScope.launch {
            playerViewModel.shuffleModeEnabled.collectLatest { isEnabled ->
                binding.ivShuffle.setColorFilter(
                    if (isEnabled) Color.parseColor("#1DB954") else Color.WHITE
                )
            }
        }

        lifecycleScope.launch {
            playerViewModel.repeatMode.collectLatest { mode ->
                when (mode) {
                    Player.REPEAT_MODE_OFF -> {
                        binding.ivRepeat.setImageResource(R.drawable.repeat)
                        binding.ivRepeat.setColorFilter(Color.WHITE)
                    }
                    Player.REPEAT_MODE_ALL -> {
                        binding.ivRepeat.setImageResource(R.drawable.repeat)
                        binding.ivRepeat.setColorFilter(Color.parseColor("#1DB954"))
                    }
                    Player.REPEAT_MODE_ONE -> {
                        binding.ivRepeat.setImageResource(R.drawable.ic_repeat_one)
                        binding.ivRepeat.setColorFilter(Color.parseColor("#1DB954"))
                    }
                }
            }
        }

        lifecycleScope.launch {
            combine(playerViewModel.progress, playerViewModel.duration) { progress, duration ->
                progress to duration
            }.collectLatest { (progress, duration) ->
                if (duration > 0) {
                    binding.miniPlayerTimeBar.setDuration(duration)
                    binding.miniPlayerTimeBar.setPosition(progress)
                }
            }
        }
    }
}

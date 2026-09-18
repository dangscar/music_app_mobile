package com.nlhd.feature_settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.nlhd.feature_settings.databinding.FragmentSettingsBinding

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupUI()
        setupListeners()
    }

    private fun setupUI() {
        with(binding) {
            // Account
            itemAccount.ivIcon.setImageResource(R.drawable.ic_account)
            itemAccount.tvTitle.text = getString(R.string.account_title)
            itemAccount.tvSubtitle.text = getString(R.string.account_subtitle)

            // Content
            itemContent.ivIcon.setImageResource(R.drawable.ic_content)
            itemContent.tvTitle.text = getString(R.string.content_title)
            itemContent.tvSubtitle.text = getString(R.string.content_subtitle)

            // Privacy
            itemPrivacy.ivIcon.setImageResource(R.drawable.ic_privacy)
            itemPrivacy.tvTitle.text = getString(R.string.privacy_title)
            itemPrivacy.tvSubtitle.text = getString(R.string.privacy_subtitle)

            // Playback
            itemPlayback.ivIcon.setImageResource(R.drawable.ic_playback)
            itemPlayback.tvTitle.text = getString(R.string.playback_title)
            itemPlayback.tvSubtitle.text = getString(R.string.playback_subtitle)

            // Notifications
            itemNotifications.ivIcon.setImageResource(R.drawable.ic_notifications)
            itemNotifications.tvTitle.text = getString(R.string.notifications_title)
            itemNotifications.tvSubtitle.text = getString(R.string.notifications_subtitle)

            // Devices
            itemDevices.ivIcon.setImageResource(R.drawable.ic_devices)
            itemDevices.tvTitle.text = getString(R.string.apps_devices_title)
            itemDevices.tvSubtitle.text = getString(R.string.apps_devices_subtitle)

            // Data Saver
            itemDataSaver.ivIcon.setImageResource(R.drawable.ic_data_saver)
            itemDataSaver.tvTitle.text = getString(R.string.data_saving_title)
            itemDataSaver.tvSubtitle.text = getString(R.string.data_saving_subtitle)

            // Quality
            itemQuality.ivIcon.setImageResource(R.drawable.ic_quality)
            itemQuality.tvTitle.text = getString(R.string.media_quality_title)
            itemQuality.tvSubtitle.text = getString(R.string.media_quality_subtitle)

            // Ads
            itemAds.ivIcon.setImageResource(R.drawable.ic_ads)
            itemAds.tvTitle.text = getString(R.string.ads_title)
            itemAds.tvSubtitle.text = getString(R.string.ads_subtitle)

            // About
            itemAbout.ivIcon.setImageResource(R.drawable.ic_about)
            itemAbout.tvTitle.text = getString(R.string.about_title)
            itemAbout.tvSubtitle.text = getString(R.string.about_subtitle)
        }
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.itemAccount.root.setOnClickListener {
            findNavController().navigate(R.id.accountSettingsFragment)
        }

        binding.itemContent.root.setOnClickListener {
            findNavController().navigate(R.id.contentDisplaySettingsFragment)
        }

        binding.itemPrivacy.root.setOnClickListener {
            findNavController().navigate(R.id.privacySocialSettingsFragment)
        }

        binding.itemPlayback.root.setOnClickListener {
            findNavController().navigate(R.id.playbackSettingsFragment)
        }

        binding.itemNotifications.root.setOnClickListener {
            findNavController().navigate(R.id.notificationsSettingsFragment)
        }

        binding.itemDevices.root.setOnClickListener {
            findNavController().navigate(R.id.appsDevicesSettingsFragment)
        }

        binding.itemDataSaver.root.setOnClickListener {
            findNavController().navigate(R.id.dataSavingSettingsFragment)
        }

        binding.itemQuality.root.setOnClickListener {
            findNavController().navigate(R.id.mediaQualitySettingsFragment)
        }

        binding.itemAds.root.setOnClickListener {
            findNavController().navigate(R.id.advertisementsSettingsFragment)
        }

        binding.itemAbout.root.setOnClickListener {
            findNavController().navigate(R.id.aboutSupportSettingsFragment)
        }

        binding.btnLogout.setOnClickListener {
            // Handle logout
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

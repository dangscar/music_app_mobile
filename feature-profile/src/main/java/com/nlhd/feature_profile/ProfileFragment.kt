package com.nlhd.feature_profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import coil.load
import com.nlhd.feature_profile.databinding.FragmentProfileBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProfileViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupListeners()
        observeViewModel()
    }

    private fun setupListeners() {
        binding.ivBack.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.btnLogout.setOnClickListener {
            viewModel.logout()
        }

        binding.btnEditProfile.setOnClickListener {
            val actionId = resources.getIdentifier("action_profileFragment_to_editProfileFragment", "id", requireActivity().packageName)
            if (actionId != 0) {
                findNavController().navigate(actionId)
            }
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.profile.collectLatest { userResponse ->
                        userResponse?.data?.let { user ->
                            binding.tvUsername.text = user.username
                            binding.tvEmail.text = user.email
                            binding.ivAvatar.load(user.avatar) {
                                placeholder(R.drawable.ic_logo_placeholder)
                                error(R.drawable.ic_logo_placeholder)
                            }
                        }
                    }
                }

                launch {
                    viewModel.isLoading.collectLatest { isLoading ->
                        binding.btnLogout.isEnabled = !isLoading
                    }
                }

                launch {
                    viewModel.logoutEvent.collectLatest { result ->
                        val message = result.getOrNull()?.message
                            ?: result.exceptionOrNull()?.message
                            ?: "Logged out successfully"
                        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                        navigateToIntro()
                    }
                }
            }
        }
    }

    private fun navigateToIntro() {
        try {
            val intent = Intent(requireContext(), Class.forName("com.nlhd.feature_auth.IntroActivity"))
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            requireActivity().finish()
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Could not navigate to intro screen", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

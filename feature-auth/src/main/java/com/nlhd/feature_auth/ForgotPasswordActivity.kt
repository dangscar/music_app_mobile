package com.nlhd.feature_auth

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.nlhd.feature_auth.databinding.ActivityForgotPasswordBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityForgotPasswordBinding
    private val viewModel: ForgotPasswordViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityForgotPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupListeners()
        observeViewModel()
    }

    private fun setupListeners() {
        binding.ivBack.setOnClickListener {
            handleBackPress()
        }

        binding.btnSendOtp.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            viewModel.sendOtp(email)
        }

        binding.btnVerifyOtp.setOnClickListener {
            val otp = binding.etOtp.text.toString().trim()
            viewModel.verifyOtp(otp)
        }

        binding.tvResendOtp.setOnClickListener {
            if (viewModel.userEmail.isNotEmpty()) {
                viewModel.sendOtp(viewModel.userEmail)
            }
        }

        binding.btnResetPassword.setOnClickListener {
            val newPassword = binding.etNewPassword.text.toString().trim()
            val confirmPassword = binding.etConfirmPassword.text.toString().trim()
            viewModel.resetPassword(newPassword, confirmPassword)
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.step.collect { step ->
                        renderStep(step)
                    }
                }
                launch {
                    viewModel.isLoading.collect { isLoading ->
                        binding.btnSendOtp.isEnabled = !isLoading
                        binding.btnSendOtp.text = if (isLoading) "Sending..." else "Send OTP"

                        binding.btnVerifyOtp.isEnabled = !isLoading
                        binding.btnVerifyOtp.text = if (isLoading) "Verifying..." else "Verify OTP"

                        binding.btnResetPassword.isEnabled = !isLoading
                        binding.btnResetPassword.text = if (isLoading) "Resetting..." else "Reset Password"
                    }
                }
                launch {
                    viewModel.error.collect { errorMsg ->
                        Toast.makeText(this@ForgotPasswordActivity, errorMsg, Toast.LENGTH_LONG).show()
                    }
                }
                launch {
                    viewModel.message.collect { msg ->
                        Toast.makeText(this@ForgotPasswordActivity, msg, Toast.LENGTH_SHORT).show()
                    }
                }
                launch {
                    viewModel.resetSuccess.collect { success ->
                        if (success) {
                            finish()
                        }
                    }
                }
            }
        }
    }

    private fun renderStep(step: ForgotPasswordStep) {
        when (step) {
            ForgotPasswordStep.EMAIL -> {
                binding.tvHeaderTitle.text = "Forgot Password"
                binding.clStepEmail.visibility = View.VISIBLE
                binding.clStepOtp.visibility = View.GONE
                binding.clStepResetPassword.visibility = View.GONE
            }
            ForgotPasswordStep.OTP -> {
                binding.tvHeaderTitle.text = "Verify OTP"
                binding.clStepEmail.visibility = View.GONE
                binding.clStepOtp.visibility = View.VISIBLE
                binding.clStepResetPassword.visibility = View.GONE
                binding.tvStep2Subtitle.text = "An OTP code has been sent to ${viewModel.userEmail}. Please enter it below."
            }
            ForgotPasswordStep.RESET_PASSWORD -> {
                binding.tvHeaderTitle.text = "New Password"
                binding.clStepEmail.visibility = View.GONE
                binding.clStepOtp.visibility = View.GONE
                binding.clStepResetPassword.visibility = View.VISIBLE
            }
        }
    }

    private fun handleBackPress() {
        when (viewModel.step.value) {
            ForgotPasswordStep.EMAIL -> finish()
            ForgotPasswordStep.OTP -> viewModel.backToStep(ForgotPasswordStep.EMAIL)
            ForgotPasswordStep.RESET_PASSWORD -> viewModel.backToStep(ForgotPasswordStep.OTP)
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (viewModel.step.value != ForgotPasswordStep.EMAIL) {
            handleBackPress()
        } else {
            super.onBackPressed()
        }
    }
}

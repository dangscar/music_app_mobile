package com.nlhd.feature_auth

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.nlhd.feature_auth.databinding.ActivityRegisterBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding
    private val viewModel: RegisterViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupBackPress()
        setupListeners()
        observeViewModel()

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun setupBackPress() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (!viewModel.handleBackPressed()) {
                    finish()
                }
            }
        })
    }

    private fun setupListeners() {
        binding.btnSendOtp.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            viewModel.sendOtp(email)
        }

        binding.btnVerifyOtp.setOnClickListener {
            val otp = binding.etOtp.text.toString().trim()
            viewModel.verifyOtp(otp)
        }

        binding.btnResendOtp.setOnClickListener {
            viewModel.resendOtp()
        }

        binding.btnRegister.setOnClickListener {
            val username = binding.etUsername.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            viewModel.register(username, password)
        }

        binding.tvLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.currentStep.collectLatest { step ->
                        updateUiForStep(step)
                    }
                }

                launch {
                    viewModel.isLoading.collectLatest { isLoading ->
                        binding.btnSendOtp.isEnabled = !isLoading
                        binding.btnSendOtp.text = if (isLoading) "Sending OTP..." else "Send OTP"

                        binding.btnVerifyOtp.isEnabled = !isLoading
                        binding.btnVerifyOtp.text = if (isLoading) "Verifying..." else "Verify OTP"

                        binding.btnRegister.isEnabled = !isLoading
                        binding.btnRegister.text = if (isLoading) "Creating Account..." else "Complete Registration"

                        binding.btnResendOtp.isEnabled = !isLoading
                    }
                }

                launch {
                    viewModel.error.collectLatest { message ->
                        Log.d("AAA", message)
                        Toast.makeText(this@RegisterActivity, message, Toast.LENGTH_LONG).show()
                    }
                }

                launch {
                    viewModel.message.collectLatest { message ->
                        Toast.makeText(this@RegisterActivity, message, Toast.LENGTH_SHORT).show()
                        Log.d("AAA", message)
                    }
                }

                launch {
                    viewModel.registerSuccess.collectLatest {
                        navigateToMain()
                    }
                }
            }
        }
    }

    private fun updateUiForStep(step: RegisterStep) {
        when (step) {
            RegisterStep.SEND_OTP -> {
                binding.tvStepIndicator.text = "Step 1 of 3"
                binding.tvTitle.text = "Create Account"
                binding.tvSubtitle.text = "Enter your email to receive an OTP code"
                binding.layoutStep1.visibility = View.VISIBLE
                binding.layoutStep2.visibility = View.GONE
                binding.layoutStep3.visibility = View.GONE
                binding.tvOr.visibility = View.VISIBLE
                binding.llSocial.visibility = View.VISIBLE
            }
            RegisterStep.VERIFY_OTP -> {
                binding.tvStepIndicator.text = "Step 2 of 3"
                binding.tvTitle.text = "Verify Email"
                binding.tvSubtitle.text = "Enter the 6-digit code sent to your email"
                binding.tvOtpInfo.text = "An OTP code has been sent to ${viewModel.email.value}"
                binding.layoutStep1.visibility = View.GONE
                binding.layoutStep2.visibility = View.VISIBLE
                binding.layoutStep3.visibility = View.GONE
                binding.tvOr.visibility = View.GONE
                binding.llSocial.visibility = View.GONE
            }
            RegisterStep.REGISTER_INFO -> {
                binding.tvStepIndicator.text = "Step 3 of 3"
                binding.tvTitle.text = "Account Details"
                binding.tvSubtitle.text = "Choose your username and password"
                binding.layoutStep1.visibility = View.GONE
                binding.layoutStep2.visibility = View.GONE
                binding.layoutStep3.visibility = View.VISIBLE
                binding.tvOr.visibility = View.GONE
                binding.llSocial.visibility = View.GONE
            }
        }
    }

    private fun navigateToMain() {
        try {
            val intent = Intent(this, Class.forName("com.nlhd.musicapp.MainActivity"))
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        } catch (e: Exception) {
            Toast.makeText(this, "Could not navigate to main screen", Toast.LENGTH_SHORT).show()
        }
    }
}

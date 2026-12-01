package com.smartbank.app.ui.auth

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.smartbank.app.R
import com.smartbank.app.databinding.FragmentLoginBinding
import com.smartbank.app.ui.common.BaseFragment
import com.smartbank.app.ui.common.ViewModelFactory
import com.smartbank.app.ui.common.appContainer
import com.smartbank.app.ui.common.observeEvent
import com.smartbank.app.ui.common.toast

class LoginFragment : BaseFragment<FragmentLoginBinding>(FragmentLoginBinding::inflate) {

    private val authViewModel: AuthViewModel by activityViewModels { ViewModelFactory(appContainer()) }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.btnLogin.setOnClickListener {
            authViewModel.login(
                binding.etEmail.text.toString().trim(),
                binding.etPassword.text.toString()
            )
        }
        binding.btnGoRegister.setOnClickListener { findNavController().navigate(R.id.registerFragment) }

        authViewModel.loading.observe(viewLifecycleOwner) {
            binding.progress.isVisible = it
            binding.btnLogin.isEnabled = !it
        }
        authViewModel.message.observeEvent(viewLifecycleOwner) { toast(it) }
        // Pas de navigation ici : MainActivity change d'écran dès que la session existe.
    }
}

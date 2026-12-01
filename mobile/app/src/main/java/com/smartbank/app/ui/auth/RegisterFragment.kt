package com.smartbank.app.ui.auth

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.smartbank.app.databinding.FragmentRegisterBinding
import com.smartbank.app.ui.common.BaseFragment
import com.smartbank.app.ui.common.ViewModelFactory
import com.smartbank.app.ui.common.appContainer
import com.smartbank.app.ui.common.observeEvent
import com.smartbank.app.ui.common.toast

class RegisterFragment : BaseFragment<FragmentRegisterBinding>(FragmentRegisterBinding::inflate) {

    private val authViewModel: AuthViewModel by activityViewModels { ViewModelFactory(appContainer()) }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.btnRegister.setOnClickListener {
            authViewModel.register(
                nom = binding.etName.text.toString(),
                email = binding.etEmail.text.toString().trim(),
                password = binding.etPassword.text.toString(),
                confirm = binding.etConfirm.text.toString(),
                cguAccepted = binding.cbCgu.isChecked
            )
        }
        binding.btnBack.setOnClickListener { findNavController().popBackStack() }

        authViewModel.loading.observe(viewLifecycleOwner) {
            binding.progress.isVisible = it
            binding.btnRegister.isEnabled = !it
        }
        authViewModel.message.observeEvent(viewLifecycleOwner) { toast(it) }
    }
}

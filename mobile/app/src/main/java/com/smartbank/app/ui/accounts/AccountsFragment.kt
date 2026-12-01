package com.smartbank.app.ui.accounts

import android.content.DialogInterface
import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.smartbank.app.data.model.Account
import com.smartbank.app.databinding.DialogConnectAccountBinding
import com.smartbank.app.databinding.FragmentAccountsBinding
import com.smartbank.app.ui.common.*

class AccountsFragment : BaseFragment<FragmentAccountsBinding>(FragmentAccountsBinding::inflate) {

    private val viewModel: AccountViewModel by viewModels { ViewModelFactory(appContainer()) }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val adapter = AccountAdapter()
        binding.rvAccounts.adapter = adapter

        binding.btnConnect.setOnClickListener { showConnectDialog() }
        binding.swipe.setOnRefreshListener { viewModel.refresh() }

        viewModel.accounts.observe(viewLifecycleOwner) {
            adapter.submitList(it)
            binding.tvEmpty.isVisible = it.isEmpty()
        }
        viewModel.loading.observe(viewLifecycleOwner) { binding.swipe.isRefreshing = it }
        viewModel.message.observeEvent(viewLifecycleOwner) { toast(it) }
    }

    /** POST : connecter un compte fictif (banque + identifiants de test). */
    private fun showConnectDialog() {
        val banks = viewModel.banks.value.orEmpty()
        if (banks.isEmpty()) {
            toast("Liste des banques indisponible. Nouvelle tentative en cours...")
            viewModel.loadBanks()
            return
        }

        val dialogBinding = DialogConnectAccountBinding.inflate(layoutInflater)
        dialogBinding.spBank.adapter = spinnerAdapter(requireContext(), banks.map { it.name })

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle("Connecter un compte fictif")
            .setView(dialogBinding.root)
            .setNegativeButton("Annuler", null)
            .setPositiveButton("Connecter", null)   // listener défini plus bas pour ne pas fermer si erreur
            .create()

        dialog.setOnShowListener {
            dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
                val username = dialogBinding.etUsername.text.toString().trim()
                val password = dialogBinding.etPassword.text.toString()
                if (username.isEmpty() || password.isEmpty()) {
                    toast("Saisissez l'identifiant et le mot de passe de test.")
                    return@setOnClickListener
                }
                val bank = banks[dialogBinding.spBank.selectedItemPosition]
                viewModel.connect(bank.id, username, password)
                dialog.dismiss()
            }
        }
        dialog.show()
    }

}

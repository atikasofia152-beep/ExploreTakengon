package com.example.exploretakengon.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.example.exploretakengon.R
import com.example.exploretakengon.data.db.DatabaseHelper
import com.example.exploretakengon.data.pref.SessionManager
import com.example.exploretakengon.databinding.FragmentProfileBinding
import com.example.exploretakengon.ui.auth.LoginActivity

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var sessionManager: SessionManager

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

        val context = requireContext()
        dbHelper = DatabaseHelper(context)
        sessionManager = SessionManager(context)

        setupProfileData()

        binding.btnLogout.setOnClickListener {
            showLogoutConfirmationDialog()
        }
    }

    override fun onResume() {
        super.onResume()
        setupProfileData()
    }

    private fun setupProfileData() {
        val username = sessionManager.getUsername()
        val email = sessionManager.getEmail()
        val role = sessionManager.getRole()
        val totalFav = dbHelper.getFavoriteWisata(sessionManager.getUserId()).size

        binding.tvUsername.text = username
        binding.tvEmail.text = email
        binding.tvInfoUsername.text = username
        binding.tvInfoEmail.text = email
        binding.tvTotalFav.text = totalFav.toString()

        val roleDisplay = if (role == SessionManager.ROLE_ADMIN) "ADMIN" else "USER"
        binding.tvRoleBadge.text = roleDisplay
    }

    private fun showLogoutConfirmationDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.confirm_logout_title))
            .setMessage(getString(R.string.confirm_logout_msg))
            .setPositiveButton("Logout") { _, _ ->
                sessionManager.logout()
                val intent = Intent(requireContext(), LoginActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                startActivity(intent)
            }
            .setNegativeButton(getString(R.string.btn_cancel), null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

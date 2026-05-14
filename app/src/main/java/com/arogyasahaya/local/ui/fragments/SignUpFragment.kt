package com.arogyasahaya.local.ui.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.arogyasahaya.local.database.AppDatabase
import com.arogyasahaya.local.database.UserProfileEntity
import com.arogyasahaya.local.databinding.FragmentSignUpBinding
import com.arogyasahaya.local.ui.MainActivity
import com.arogyasahaya.local.util.SessionManager
import kotlinx.coroutines.launch

class SignUpFragment : Fragment() {
    private var _binding: FragmentSignUpBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSignUpBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val db = AppDatabase.getDatabase(requireContext())
        val sessionManager = SessionManager(requireContext())

        binding.btnSignUp.setOnClickListener {
            val name = binding.etRegName.text.toString()
            val email = binding.etRegEmail.text.toString()
            val password = binding.etRegPassword.text.toString()
            val role = if (binding.rbAdmin.isChecked) "admin" else "user"

            if (name.isBlank() || email.isBlank() || password.isBlank()) {
                Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val existing = db.userDao().getUserByEmail(email)
                if (existing != null) {
                    Toast.makeText(context, "Email already exists", Toast.LENGTH_SHORT).show()
                } else {
                    val newUser = UserProfileEntity(
                        name = name,
                        email = email,
                        passwordHash = password,
                        role = role
                    )
                    db.userDao().insertProfile(newUser)
                    sessionManager.saveSession(email, name, role)
                    
                    Toast.makeText(context, "Account created successfully!", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(requireActivity(), MainActivity::class.java))
                    requireActivity().finish()
                }
            }
        }

        binding.tvGoToSignIn.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

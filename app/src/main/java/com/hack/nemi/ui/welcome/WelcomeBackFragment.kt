package com.hack.nemi.ui.welcome

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.hack.nemi.R
import com.hack.nemi.databinding.FragmentWelcomeBackBinding

class WelcomeBackFragment : Fragment() {
    private var _binding: FragmentWelcomeBackBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentWelcomeBackBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val prefs = requireContext().getSharedPreferences("nemi_prefs", Context.MODE_PRIVATE)
        val childName = prefs.getString("child_name", null)
        // Ajuste opcional del título con el nombre si existe
        childName?.let {
            // Mantener el texto base y añadir nombre (sin exceder diseño)
            // binding.textWelcomeBack.text = "BIENVENIDA DE NUEVO" // o personalizar si se requiere
        }
        binding.buttonActivateNemi.setOnClickListener {
            findNavController().navigate(R.id.nav_alerts)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

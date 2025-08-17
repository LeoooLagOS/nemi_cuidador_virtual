package com.hack.nemi.ui.security

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.hack.nemi.R
import com.hack.nemi.databinding.FragmentNemiSecurityBinding

class NemiSecurityFragment : Fragment() {
    private var _binding: FragmentNemiSecurityBinding? = null
    private val binding get() = _binding!!
    private var selectedLevel: String? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentNemiSecurityBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupButtons()
        binding.buttonNextSecurity.setOnClickListener { goNext() }
    }

    private fun setupButtons() {
        val map: Map<Button, String> = mapOf(
            binding.buttonMaxima to "MAXIMA",
            binding.buttonModerada to "MODERADA",
            binding.buttonAutonomia to "AUTONOMIA"
        )
        map.forEach { (btn, value) ->
            btn.setOnClickListener {
                selectedLevel = value
                highlightSelection(map.keys, btn)
            }
        }
    }

    private fun highlightSelection(all: Collection<Button>, selected: Button) {
        all.forEach { it.alpha = if (it == selected) 1f else 0.55f }
    }

    private fun goNext() {
        val prefs = requireContext().getSharedPreferences("nemi_prefs", Context.MODE_PRIVATE)
        prefs.edit().putString("security_level", selectedLevel ?: "MODERADA").apply()
        findNavController().navigate(R.id.nav_welcome_back)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

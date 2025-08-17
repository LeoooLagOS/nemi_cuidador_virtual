package com.hack.nemi.ui.config

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.hack.nemi.R
import com.hack.nemi.databinding.FragmentNemiConfigBinding

class NemiConfigFragment : Fragment() {
    private var _binding: FragmentNemiConfigBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentNemiConfigBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.buttonNext.setOnClickListener { proceed() }
    }

    private fun proceed() {
        val name = binding.editTextFriendName.text?.toString()?.trim().orEmpty()
        if (name.isEmpty()) {
            Toast.makeText(requireContext(), "Ingresa un nombre", Toast.LENGTH_SHORT).show(); return
        }
        val selectedId = binding.radioGroupAge.checkedRadioButtonId
        if (selectedId == -1) {
            Toast.makeText(requireContext(), "Selecciona un rango de edad", Toast.LENGTH_SHORT).show(); return
        }
        val ageLabel = view?.findViewById<RadioButton>(selectedId)?.text?.toString()?.trim().orEmpty()
        val prefs = requireContext().getSharedPreferences("nemi_prefs", Context.MODE_PRIVATE)
        prefs.edit()
            .putString("child_name", name)
            .putString("age_range", ageLabel)
            .apply()
        findNavController().navigate(R.id.nav_nemi_security)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

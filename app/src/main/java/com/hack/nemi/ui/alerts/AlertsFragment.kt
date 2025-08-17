package com.hack.nemi.ui.alerts

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.hack.nemi.databinding.FragmentAlertsBinding

class AlertsFragment : Fragment() {

    private var _binding: FragmentAlertsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAlertsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecycler()
    }

    private fun setupRecycler() {
        val alerts = listOf(
            Alert(
                timeLabel = "ALERTA 2:00 PM",
                description = "Se detectó lenguaje agresivo en un chat de Roblox",
                secondary = "¿Quieres ver más detalles?"
            ),
            Alert(
                timeLabel = "ALERTA 5:00 PM",
                description = "Se intentó agregar un contacto desconocido",
                secondary = "Revisa la solicitud"
            ),
            Alert(
                timeLabel = "ALERTA 6:00 PM",
                description = "El menor intentó acceder a una página bloqueada",
                category = "Apuestas"
            ),
            Alert(
                timeLabel = "ALERTA 10:00 AM",
                description = "Tu hijo lleva 2h jugando",
                secondary = "Le sugerimos un descanso"
            )
        )
        binding.recyclerViewAlerts.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewAlerts.adapter = AlertsAdapter(alerts)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}


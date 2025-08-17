package com.hack.nemi.ui.alerts

data class Alert(
    val timeLabel: String,        // Ej: "ALERTA 2:00 PM"
    val description: String,      // Descripción principal
    val secondary: String? = null,// Acción sugerida / categoría / sugerencia
    val category: String? = null  // Campo opcional adicional
)

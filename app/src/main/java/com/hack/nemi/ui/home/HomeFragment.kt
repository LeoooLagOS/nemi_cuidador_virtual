package com.hack.nemi.ui.home

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.ai.client.generativeai.GenerativeModel
import com.hack.nemi.BuildConfig
import com.hack.nemi.R
import com.hack.nemi.databinding.FragmentHomeBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import android.media.AudioAttributes
import android.speech.tts.UtteranceProgressListener

class HomeFragment : Fragment(), TextToSpeech.OnInitListener {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var tts: TextToSpeech
    private var isTtsInitialized = false

    private val generativeModel by lazy {
        GenerativeModel(
            modelName = "gemini-pro",
            apiKey = BuildConfig.GEMINI_API_KEY
        )
    }

    private val PRESET_GREETING = "¡Hola! Soy Nemi, tu nueva amiga digital. Estoy aquí para acompañarte mientras juegas, navegas o aprendes. Como todo buen amigo, a veces te daré consejitos para que estés segur@, y también me emociona celebrar contigo tus logros. ¿List@ para esta aventura junt@s?"

    private var pendingGreeting: String? = null
    private var hasNavigated = false
    private val GREETING_UTTERANCE_ID = "GREETING_UTTERANCE_ID"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        tts = TextToSpeech(requireContext(), this)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.buttonAccept.setOnClickListener {
            val pwd = binding.editTextPassword.text?.toString()?.trim().orEmpty()
            if (pwd.length < 4) {
                Toast.makeText(requireContext(), "Contraseña mínima 4 caracteres", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            savePassword(pwd)
            generateAndSpeakGreeting()
        }
        // Nuevo: botón SALUDAR para repetir sin navegar
        binding.buttonGreet.setOnClickListener {
            Log.d("HomeFragment", "Botón SALUDAR presionado. isTtsInitialized=$isTtsInitialized")
            speakOutOrQueue(PRESET_GREETING)
        }
    }

    private fun generateAndSpeakGreeting() {
        val fixedGreeting = PRESET_GREETING
        lifecycleScope.launch {
            try {
                generativeModel.generateContent("Genera una variación amigable (no se usará, solo prueba)")
            } catch (e: Exception) {
                Log.w("HomeFragment", "Fallo llamada Gemini, uso saludo fijo", e)
            }
            speakOutOrQueue(fixedGreeting)
            // Fallback: si en 8s no navegó (por fallo TTS) navegar igual
            delay(8000)
            navigateIfNeeded()
        }
    }

    private fun speakOutOrQueue(text: String) {
        if (isTtsInitialized) {
            speakOut(text)
        } else {
            pendingGreeting = text
        }
    }

    private fun savePassword(pwd: String) {
        // Nota: Para producción usar cifrado/hashed. Aquí simple demo.
        val prefs = requireContext().getSharedPreferences("nemi_prefs", Context.MODE_PRIVATE)
        prefs.edit().putString("password", pwd).apply()
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts.setLanguage(Locale("es", "ES"))
            Log.d("HomeFragment", "TTS inicializado. Resultado idioma=$result")
            tts.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANT)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    // no-op
                }
                override fun onError(utteranceId: String?) {
                    navigateIfNeeded() // no bloquear flujo
                }
                override fun onDone(utteranceId: String?) {
                    if (utteranceId == GREETING_UTTERANCE_ID) {
                        navigateIfNeeded()
                    }
                }
            })
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.e("TTS", "Idioma no soportado")
                navigateIfNeeded()
            } else {
                isTtsInitialized = true
                pendingGreeting?.let {
                    pendingGreeting = null
                    speakOut(it)
                }
            }
        } else {
            Log.e("TTS", "Fallo inicialización TTS status=$status")
            navigateIfNeeded()
        }
    }

    private fun speakOut(text: String) {
        if (!isTtsInitialized) return
        val params = Bundle()
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, params, GREETING_UTTERANCE_ID)
    }

    private fun navigateIfNeeded() {
        if (!hasNavigated && isAdded) {
            hasNavigated = true
            requireActivity().runOnUiThread {
                if (findNavController().currentDestination?.id == R.id.nav_home) {
                    findNavController().navigate(R.id.nav_nemi_config)
                }
            }
        }
    }

    override fun onDestroyView() {
        // No apagar TTS inmediatamente si aún hablando: retrasar un poco para permitir terminar
        viewLifecycleOwner.lifecycleScope.launch {
            delay(500)
            if (::tts.isInitialized) {
                try { tts.stop(); tts.shutdown() } catch (_: Exception) {}
            }
        }
        _binding = null
        super.onDestroyView()
    }
}
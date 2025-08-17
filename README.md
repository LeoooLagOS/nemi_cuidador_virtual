# Nemi

Asistente / compañera digital para Android con saludo guiado por TTS (Text‑to‑Speech) y soporte para generación de contenido usando Google Gemini.

## ✨ Descripción breve
Nemi ofrece un saludo introductorio hablado, guarda una contraseña básica (demo) y luego navega a una pantalla de configuración. Se apoya en:
- TextToSpeech (idioma español) con gestión de cola y callbacks.
- Google Generative AI (biblioteca `com.google.ai.client.generativeai`) para (potencial) variación de textos.
- Jetpack Navigation + Fragments.
- ViewBinding y Coroutines.

## 🧩 Características actuales
- Pantalla inicial (HomeFragment) que:
  - Valida longitud mínima de contraseña (>=4) y la persiste en `SharedPreferences` (no seguro para producción).
  - Inicializa TTS (uso de `AudioAttributes.USAGE_ASSISTANT`).
  - Lanza un saludo predefinido; intenta llamar a Gemini pero tolera fallos (usa saludo fijo si hay excepción).
  - Navega automáticamente a `nav_nemi_config` al terminar la locución o tras un fallback de 8s.
  - Botón adicional "SALUDAR" para repetir el saludo sin re‑navegar.
- Manejo robusto de casos TTS: fallback en error / idioma no soportado.

## 🏗️ Arquitectura y decisiones
- **Capas ligeras**: Un Fragment principal (HomeFragment) orquesta TTS y navegación.
- **Asincronía**: `lifecycleScope.launch` + `delay` para temporizadores de fallback.
- **Resiliencia**: Try/catch en la llamada a Gemini; navegación gated por flag `hasNavigated`.
- **Configuración dinámica**: Clave Gemini inyectada en `BuildConfig` mediante `buildConfigField`.

## 📦 Dependencias clave
(Ver `app/build.gradle.kts` para lista completa)
- AndroidX Core / AppCompat / Material / ConstraintLayout
- Navigation (fragment + ui)
- Lifecycle (ViewModel + LiveData + runtime‑ktx)
- RecyclerView, CardView
- Coroutines core 1.7.3
- Google Generative AI `0.3.0`

## 🛠️ Requisitos
- Android Studio (versión reciente con soporte para API preview indicada).
- SDK:
  - `compileSdk = 36`
  - `targetSdk = 36`
  - `minSdk = 35`

> Nota: Estos niveles apuntan a versiones muy recientes / posiblemente preview. Asegúrate de instalar los paquetes correspondientes en el SDK Manager. Ajusta a niveles estables (por ejemplo 34) si deseas mayor compatibilidad.

## 🔐 Configuración de la clave Gemini
1. Obtén una API key de Google AI (Gemini).
2. En el archivo `local.properties` o un `gradle.properties` de usuario agrega:
   ```
   GEMINI_API_KEY="TU_CLAVE_AQUI"
   ```
3. (Opcional) Para no exponer la clave en control de versiones, asegúrate de **no** commitear archivos locales.
4. El build script la inyecta en `BuildConfig.GEMINI_API_KEY` reemplazando comillas sobrantes.

## ▶️ Ejecución
Comandos Gradle (desde el directorio raíz):
```bash
./gradlew assembleDebug
./gradlew installDebug
```
Luego ejecuta la app en un dispositivo / emulador cuyo nivel de API cumpla `minSdk`.

## 🗂️ Estructura (resumida)
```
app/
  build.gradle.kts
  src/main/
    AndroidManifest.xml
    java/com/hack/nemi/ui/home/HomeFragment.kt
    res/navigation/mobile_navigation.xml (incluye nav_home y nav_nemi_config)
```

## 🔄 Flujo principal
1. Usuario ingresa contraseña y pulsa Aceptar.
2. Se valida longitud y se guarda (plaintext demo) en `SharedPreferences`.
3. Se inicializa / usa TTS para leer saludo predefinido.
4. Callback `onDone` (o fallback de 8s) dispara navegación a `nav_nemi_config`.
5. Botón "SALUDAR" puede repetir el saludo si se desea.

## 🗣️ TextToSpeech
- Idioma: `Locale("es", "ES")`.
- Parámetros de audio ajustados a uso de asistente.
- Listener maneja `onDone` y errores para no bloquear navegación.

## 🧪 Pruebas
Actualmente solo dependencias de test básicas (`junit`, `androidx.test`). No hay pruebas unitarias específicas para HomeFragment. Se recomienda añadir:
- Test de navegación tras saludo (usando `FragmentScenario`).
- Test de fallback de 8s cuando TTS no se inicializa.

## ⚠️ Notas de seguridad
- La contraseña se almacena en texto plano en `SharedPreferences`. Para producción: usar hashing (p.ej. Argon2 / bcrypt) o cifrado con `EncryptedSharedPreferences` / Jetpack Security.
- No se validan políticas de complejidad.
- La llamada a Gemini actualmente no usa la respuesta (demostración). El prompt debe limpiarse si se incorporan datos sensibles.

## 🚀 Posibles mejoras (Roadmap)
- Sustituir saludo fijo por generación dinámica con caching offline.
- Pantalla de configuración real tras `nav_nemi_config`.
- Persistencia segura de credenciales.
- Tests instrumentados de accesibilidad (TalkBack / contraste).
- Internacionalización (ES / EN).
- Modo sin conexión: fallback a una lista de saludos locales.

## 📝 Licencia
(Indicar licencia aquí, por ejemplo MIT o Apache-2.0. Añade un archivo LICENSE.)

## 🤝 Contribuir
1. Haz un fork.
2. Crea rama feature: `git checkout -b feature/nueva-funcionalidad`.
3. Commit: `git commit -m "feat: añade ..."`.
4. Push y PR.

## ❓ FAQ rápida
| Pregunta | Respuesta |
|----------|-----------|
| ¿Por qué no suena el saludo? | Verifica permisos de volumen / TTS instalado y soporte de idioma. |
| ¿Qué pasa si Gemini falla? | Se usa el saludo fijo y se navega igual. |
| ¿Necesito siempre la API key? | El saludo fijo funciona sin clave, pero futuras funciones generativas la exigirán. |

---
Hecho con Kotlin, Jetpack y curiosidad. ¡Disfruta explorando Nemi!


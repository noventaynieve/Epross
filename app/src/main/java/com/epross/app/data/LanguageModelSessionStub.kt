package com.epross.app.data

import android.util.Log
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class LanguageModelSessionStub {

    fun generateResponse(prompt: String): Flow<String> = flow {
        Log.d("LanguageModelSession", "Procesando consulta astronómica/agronómica: '$prompt'")
        val lowercasePrompt = prompt.lowercase()
        val fullText = when {
            lowercasePrompt.contains("roya") || lowercasePrompt.contains("hongo") ->
                "🌾 *Análisis Agronómico - Control de Roya*\n\n" +
                "1. **Síntomas:** Pústulas de color anaranjado en el envés de las hojas.\n" +
                "2. **Tratamiento recomendado:** Aplicación de fungicidas sistémicos a base de Triazoles (ej. Ciproconazol o Epoxiconazol) combinados con Estrobilurinas.\n" +
                "3. **Manejo Cultural:** Mejorar la aireación del cultivo mediante poda de ventilación y evitar el exceso de nitrógeno.\n" +
                "4. **Dosis:** 0.5 L/ha diluido en 200 Litros de agua."

            lowercasePrompt.contains("mosca blanca") || lowercasePrompt.contains("plaga") ->
                "🐛 *Análisis Agronómico - Mosca Blanca (Bemisia tabaci)*\n\n" +
                "1. **Acción Inmediata:** Aplicar jabón potásico al 2% o aceite de Neem en horas tempranas de la mañana.\n" +
                "2. **Control Biológico:** Introducción de parasitoides como *Encarsia formosa* o *Chrysoperla carnea*.\n" +
                "3. **Monitoreo:** Colocar trampas cromáticas amarillas pegajosas (1 por cada 100 m²).\n" +
                "4. **Prevención:** Eliminar malezas hospederas en los bordes del lote."

            lowercasePrompt.contains("npk") || lowercasePrompt.contains("fertiliz") || lowercasePrompt.contains("nutri") ->
                "🌱 *Recomendación de Nutrición de Cultivos*\n\n" +
                "1. **Fase Vegetativa:** Usar fórmula rica en Nitrógeno (NPK 20-10-10) a razón de 150 kg/ha para estimular follaje.\n" +
                "2. **Fase de Floración/Llenado:** Cambiar a NPK 12-24-12 o suplemento de Potasio (KNO3) a 100 kg/ha.\n" +
                "3. **Recomendación:** Aplicar en franja o drench junto al riego temprano para mayor asimilación foliar y radicular."

            lowercasePrompt.contains("riego") || lowercasePrompt.contains("agua") ->
                "💧 *Optimización de Riego e Hidratación*\n\n" +
                "1. **Frecuencia Sugerida:** Riego por goteo de 45 minutos cada 2 días en suelo franco-arenoso.\n" +
                "2. **Volumen:** Mantener humedad del suelo al 70-80% de la capacidad de campo durante el llenado de fruto.\n" +
                "3. **Recomendación climática:** Reducir 30% si se pronostican lluvias locales mayores a 15 mm."

            else ->
                "🤖 *Asistente Agronómico Epross*\n\n" +
                "He analizado tu consulta sobre: '$prompt'.\n\n" +
                "📌 **Sugerencia técnica:** Para maximizar el rendimiento de tu lote, se recomienda realizar un muestreo foliar y verificar los niveles de humedad del suelo antes de realizar aplicaciones de insumos.\n\n" +
                "¿Deseas generar un reporte de campo o calcular la dosis específica para tu superficie?"
        }

        val words = fullText.split(" ")
        var current = ""
        for (i in words.indices) {
            current += if (i == 0) words[i] else " " + words[i]
            emit(current)
            delay(35)
        }
        Log.d("LanguageModelSession", "Respuesta generada completamente.")
    }
}

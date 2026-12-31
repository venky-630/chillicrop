package com.example.core

import android.content.Context
import android.content.Intent
import com.example.data.model.PlantDiagnosis

object ShareUtils {
    fun shareDiagnosis(context: Context, diagnosis: PlantDiagnosis) {
        val pesticideLines = if (diagnosis.pesticides.isEmpty()) {
            "• No pesticide spray needed right now."
        } else {
            diagnosis.pesticides.joinToString("\n") {
                "• ${it.name} (${it.type}) — ${it.dosage} | ${it.frequency}"
            }
        }
        val fertilizerLines = if (diagnosis.fertilizers.isEmpty()) {
            "• Continue regular balanced nutrition."
        } else {
            diagnosis.fertilizers.joinToString("\n") {
                "• ${it.name} — ${it.dosage} (${it.method})"
            }
        }
        val precautionsLines = diagnosis.precautions.joinToString("\n") { "• $it" }

        val text = buildString {
            appendLine("ChilliGuard Plant Report")
            appendLine("━━━━━━━━━━━━━━━━━━━━")
            appendLine("Result: ${diagnosis.diseaseName} (${diagnosis.confidencePercent}% confidence)")
            appendLine("Plant Condition: ${diagnosis.healthScore}/100 • Severity: ${diagnosis.severity}")
            appendLine("Pesticide Needed: ${if (diagnosis.needsPesticide) "YES" else "NO"}")
            if (diagnosis.pesticideUrgencyReason.isNotBlank()) {
                appendLine("Why: ${diagnosis.pesticideUrgencyReason}")
            }
            appendLine()
            appendLine("Condition Summary:")
            appendLine(diagnosis.overallConditionSummary)
            appendLine()
            appendLine("Precautions:")
            appendLine(precautionsLines)
            appendLine()
            appendLine("Recommended Pesticides:")
            appendLine(pesticideLines)
            appendLine()
            appendLine("Fertilizers & Nutrients:")
            appendLine(fertilizerLines)
            appendLine()
            appendLine("Watering: ${diagnosis.wateringAdvice}")
        }

        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "ChilliGuard Report: ${diagnosis.diseaseName}")
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(sendIntent, "Share Plant Report"))
    }
}

package com.example.core

import android.content.Context
import android.content.Intent
import com.example.data.local.BodyMeasurementEntity
import com.example.data.local.MealEntryEntity
import com.example.data.local.WorkoutSessionEntity
import org.json.JSONArray
import org.json.JSONObject

object DataExporter {

    fun buildJsonExport(
        sessions: List<WorkoutSessionEntity>,
        meals: List<MealEntryEntity>,
        measurements: List<BodyMeasurementEntity>
    ): String {
        val root = JSONObject()
        root.put("app", "Better Everyday")
        root.put("exportedAt", DateUtils.todayIso())

        val sessionsArr = JSONArray()
        sessions.forEach { s ->
            sessionsArr.put(
                JSONObject().apply {
                    put("date", s.date)
                    put("dayNumber", s.dayNumber)
                    put("title", s.titleSnapshot)
                    put("status", s.status)
                    put("completedSets", s.completedSets)
                    put("totalSets", s.totalSets)
                    put("totalVolumeKg", s.totalVolumeKg)
                    put("durationMinutes", s.durationMinutes)
                    put("estimatedCaloriesBurned", s.estimatedCaloriesBurned)
                }
            )
        }
        root.put("workoutSessions", sessionsArr)

        val mealsArr = JSONArray()
        meals.forEach { m ->
            mealsArr.put(
                JSONObject().apply {
                    put("date", m.date)
                    put("mealType", m.mealType)
                    put("foodName", m.foodName)
                    put("servingGrams", m.servingGrams)
                    put("calories", m.calories)
                    put("proteinG", m.proteinG)
                    put("carbsG", m.carbsG)
                    put("fatG", m.fatG)
                }
            )
        }
        root.put("meals", mealsArr)

        val bodyArr = JSONArray()
        measurements.forEach { b ->
            bodyArr.put(
                JSONObject().apply {
                    put("date", b.date)
                    put("weightKg", b.weightKg)
                    put("bodyFatPct", b.bodyFatPct ?: JSONObject.NULL)
                    put("chestCm", b.chestCm ?: JSONObject.NULL)
                    put("waistCm", b.waistCm ?: JSONObject.NULL)
                    put("armsCm", b.armsCm ?: JSONObject.NULL)
                    put("shouldersCm", b.shouldersCm ?: JSONObject.NULL)
                    put("thighsCm", b.thighsCm ?: JSONObject.NULL)
                }
            )
        }
        root.put("bodyMeasurements", bodyArr)
        return root.toString(2)
    }

    fun buildWorkoutsCsv(sessions: List<WorkoutSessionEntity>): String {
        val sb = StringBuilder()
        sb.appendLine("date,day_number,title,status,completed_sets,total_sets,total_volume_kg,duration_min,est_kcal")
        sessions.forEach { s ->
            val cleanTitle = s.titleSnapshot.replace(",", " ")
            sb.appendLine(
                "${s.date},${s.dayNumber},\"$cleanTitle\",${s.status},${s.completedSets},${s.totalSets},${s.totalVolumeKg},${s.durationMinutes},${s.estimatedCaloriesBurned}"
            )
        }
        return sb.toString()
    }

    fun shareText(context: Context, title: String, content: String, mimeType: String = "text/plain") {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, content)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chooser = Intent.createChooser(intent, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }
}

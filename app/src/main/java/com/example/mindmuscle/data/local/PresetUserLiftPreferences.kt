package com.example.mindmuscle.data.local

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

data class SavedLiftInput(
    val weightText: String,
    val repsText: String
)

@Singleton
class PresetUserLiftPreferences @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun load(exerciseId: Int): SavedLiftInput? {
        val w = prefs.getString(keyW(exerciseId), null) ?: return null
        val r = prefs.getString(keyR(exerciseId), null) ?: return null
        if (w.isBlank() && r.isBlank()) return null
        return SavedLiftInput(w, r)
    }

    fun save(exerciseId: Int, weightText: String, repsText: String) {
        prefs.edit()
            .putString(keyW(exerciseId), weightText.trim())
            .putString(keyR(exerciseId), repsText.trim())
            .apply()
    }

    private fun keyW(id: Int) = "w_$id"
    private fun keyR(id: Int) = "r_$id"

    companion object {
        private const val PREFS = "preset_user_lift_inputs"
    }
}

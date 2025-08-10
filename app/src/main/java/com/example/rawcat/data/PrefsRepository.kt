package com.example.rawcat.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class PrefsRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("rawcat_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun loadIngredients(): MutableList<Ingredient> {
        val json = prefs.getString(KEY_INGREDIENTS, null)
        return if (json.isNullOrBlank()) {
            defaultIngredients().toMutableList().also { saveIngredients(it) }
        } else {
            runCatching {
                val type = object : TypeToken<List<Ingredient>>() {}.type
                val list: List<Ingredient> = gson.fromJson(json, type)
                list.toMutableList()
            }.getOrElse {
                defaultIngredients().toMutableList().also { saveIngredients(it) }
            }
        }
    }

    fun saveIngredients(list: List<Ingredient>) {
        val json = gson.toJson(list)
        prefs.edit().putString(KEY_INGREDIENTS, json).apply()
    }

    private fun defaultIngredients(): List<Ingredient> = listOf(
        Ingredient(id = "pork", name = "Pork", fatPercent = 11.0, included = true),
        Ingredient(id = "pork_loin", name = "Pork Loin", fatPercent = 6.0, included = true),
        Ingredient(id = "chicken", name = "Chicken", fatPercent = 0.0, included = true),
        Ingredient(id = "chicken_thigh", name = "Chicken Thigh", fatPercent = 15.0, included = true),
        Ingredient(id = "heart", name = "Heart", fatPercent = 0.0, included = true),
        Ingredient(id = "kidney", name = "Kidney", fatPercent = 0.0, included = true)
    )

    companion object {
        private const val KEY_INGREDIENTS = "ingredients_v1"
    }
}

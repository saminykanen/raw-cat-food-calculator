package com.example.rawcat

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.rawcat.data.Ingredient
import com.example.rawcat.data.PrefsRepository
import com.example.rawcat.data.SupplementResult
import com.example.rawcat.data.Totals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.ceil

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = PrefsRepository(app)

    private val _ingredients = MutableStateFlow<List<Ingredient>>(emptyList())
    val ingredients: StateFlow<List<Ingredient>> = _ingredients.asStateFlow()

    private val _totals = MutableStateFlow(
        Totals(0.0, 0.0, 0.0, 0.0, 0, SupplementResult(0.0, 0.0, 0.0, 0.0))
    )
    val totals: StateFlow<Totals> = _totals.asStateFlow()

    init {
        val list = repo.loadIngredients()
        _ingredients.value = list
        recalc()
    }

    fun updateWeight(id: String, grams: Double) {
        _ingredients.value = _ingredients.value.map { if (it.id == id) it.copy(weightGrams = grams) else it }
        recalcAndSave()
    }

    fun toggleIncluded(id: String, included: Boolean) {
        _ingredients.value = _ingredients.value.map { if (it.id == id) it.copy(included = included) else it }
        recalcAndSave()
    }

    fun updateNameFat(id: String, name: String, fatPercent: Double) {
        _ingredients.value = _ingredients.value.map { if (it.id == id) it.copy(name = name, fatPercent = fatPercent) else it }
        recalcAndSave()
    }

    fun addIngredient(name: String, fatPercent: Double) {
        val newId = generateId(name)
        _ingredients.value = _ingredients.value + Ingredient(id = newId, name = name, fatPercent = fatPercent, included = true, weightGrams = 0.0)
        recalcAndSave()
    }

    fun removeIngredient(id: String) {
        _ingredients.value = _ingredients.value.filterNot { it.id == id }
        recalcAndSave()
    }

    private fun recalcAndSave() {
        recalc()
        save()
    }

    private fun save() {
        viewModelScope.launch(Dispatchers.IO) {
            repo.saveIngredients(_ingredients.value)
        }
    }

    private fun recalc() {
        val meats = _ingredients.value.filter { it.included }
        val totalMeat = meats.sumOf { it.weightGrams }
        val totalFat = meats.sumOf { it.weightGrams * (it.fatPercent / 100.0) }
        val fatPercent = if (totalMeat > 0) (totalFat / totalMeat) * 100.0 else 0.0

        // Supplements per kg of meat
        val kg = totalMeat / 1000.0
        val felini = 12.5 * kg
        val waterCups = 0.5 * kg
        val psylliumTsp = 1.5 * kg
        val eggYolks = 1.5 * kg

        // Convert supplements to grams for final weight
        val waterGrams = waterCups * 236.59
        val psylliumGrams = psylliumTsp * 4.93
        val eggYolkGrams = eggYolks * 17.0

        val totalWithSupp = totalMeat + felini + waterGrams + psylliumGrams + eggYolkGrams
        val boxes = ceil(totalWithSupp / 350.0).toInt()

        _totals.value = Totals(
            totalMeatGrams = totalMeat,
            totalWithSupplementsGrams = totalWithSupp,
            totalFatGrams = totalFat,
            totalFatPercent = fatPercent,
            boxesNeeded = boxes,
            supplement = SupplementResult(
                feliniGrams = felini,
                waterCups = waterCups,
                psylliumTsp = psylliumTsp,
                eggYolks = eggYolks
            )
        )
    }

    private fun generateId(name: String): String {
        val base = name.lowercase().replace("[^a-z0-9]+".toRegex(), "_").trim('_')
        var id = base.ifBlank { "custom" }
        var idx = 1
        val existing = _ingredients.value.map { it.id }.toSet()
        while (existing.contains(id)) {
            id = "${base}_${idx}"
            idx++
        }
        return id
    }
}

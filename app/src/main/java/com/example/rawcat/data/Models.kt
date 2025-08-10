package com.example.rawcat.data

data class Ingredient(
    val id: String,
    var name: String,
    var fatPercent: Double,
    var included: Boolean = true,
    var weightGrams: Double = 0.0
)

data class SupplementResult(
    val feliniGrams: Double,
    val waterCups: Double,
    val psylliumTsp: Double,
    val eggYolks: Double
)

data class Totals(
    val totalMeatGrams: Double,
    val totalWithSupplementsGrams: Double,
    val totalFatGrams: Double,
    val totalFatPercent: Double,
    val boxesNeeded: Int,
    val supplement: SupplementResult
)

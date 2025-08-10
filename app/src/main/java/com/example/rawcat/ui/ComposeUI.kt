package com.example.rawcat.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.KeyboardType
import com.example.rawcat.MainViewModel
import com.example.rawcat.data.Ingredient
import com.example.rawcat.data.Totals

@Composable
fun RawCatApp(viewModel: MainViewModel) {
    val ingredients by viewModel.ingredients.collectAsState()
    val totals by viewModel.totals.collectAsState()
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize().padding(16.dp)) {
                Text("Raw Cat Food Calculator", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                IngredientList(
                    itemsList = ingredients,
                    totalMeat = totals.totalMeatGrams,
                    modifier = Modifier.weight(1f),
                    onChangeWeight = { id, value ->
                    val g = value.toDoubleOrNull() ?: 0.0
                    viewModel.updateWeight(id, g)
                }, onToggle = { id, v -> viewModel.toggleIncluded(id, v) }
                )
                Spacer(Modifier.height(12.dp))
                SummaryCard(totals)
                Spacer(Modifier.height(12.dp))
                AddIngredientRow(onAdd = { name, fat -> viewModel.addIngredient(name, fat) })
            }
        }
    }
}

@Composable
fun IngredientList(
    itemsList: List<Ingredient>,
    totalMeat: Double,
    modifier: Modifier = Modifier,
    onChangeWeight: (String, String) -> Unit,
    onToggle: (String, Boolean) -> Unit
) {
    LazyColumn(modifier) {
        items(itemsList, key = { it.id }) { item ->
            IngredientRow(item, totalMeat, onChangeWeight, onToggle)
            Divider()
        }
    }
}

@Composable
fun IngredientRow(
    item: Ingredient,
    totalMeat: Double,
    onChangeWeight: (String, String) -> Unit,
    onToggle: (String, Boolean) -> Unit
) {
    var text by remember(item.id) { mutableStateOf(if (item.weightGrams == 0.0) "" else item.weightGrams.toString()) }
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(item.name, style = MaterialTheme.typography.titleMedium)
            val percent = if (totalMeat > 0.0) (item.weightGrams / totalMeat * 100.0) else 0.0
            val fatG = item.weightGrams * (item.fatPercent / 100.0)
            Text("%: ${format(percent)} • Fat: ${format(fatG)} g • Fat%: ${format(item.fatPercent)}")
        }
        Switch(checked = item.included, onCheckedChange = { onToggle(item.id, it) })
        Spacer(Modifier.width(8.dp))
        OutlinedTextField(
            value = text,
            onValueChange = { text = it; onChangeWeight(item.id, it) },
            label = { Text("g") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.width(120.dp)
        )
    }
}

@Composable
fun SummaryCard(totals: Totals) {
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Total meat: ${format(totals.totalMeatGrams)} g")
            Text("Total with additives: ${format(totals.totalWithSupplementsGrams)} g")
            Text("Total fat: ${format(totals.totalFatGrams)} g (${format(totals.totalFatPercent)}%)")
            Text("Boxes needed (350g): ${totals.boxesNeeded}")
            Divider()
            Text("Felini: ${format(totals.supplement.feliniGrams)} g")
            Text("Water: ${format(totals.supplement.waterCups)} cups")
            Text("Psyllium: ${format(totals.supplement.psylliumTsp)} tsp")
            Text("Egg yolks: ${format(totals.supplement.eggYolks)}")
        }
    }
}

@Composable
fun AddIngredientRow(onAdd: (String, Double) -> Unit) {
    var name by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }
    Row(verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(8.dp))
        OutlinedTextField(value = fat, onValueChange = { fat = it }, label = { Text("Fat %") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.width(120.dp))
        Spacer(Modifier.width(8.dp))
        Button(onClick = { val f = fat.toDoubleOrNull() ?: 0.0; if (name.isNotBlank()) onAdd(name.trim(), f); name = ""; fat = "" }) { Text("Add") }
    }
}

private fun format(v: Double): String = String.format("%.2f", v)

package com.example.healthandfitness.ui.screens.diet

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.healthandfitness.ui.theme.HealthAndFitnessTheme
import com.example.healthandfitness.ui.components.SectionHeader
import com.example.healthandfitness.R

@Composable
fun MealSelectScreen(onNext: () -> Unit, modifier: Modifier = Modifier) {
    val options = listOf(
        "Breakfast" to R.drawable.ic_meal_breakfast,
        "Lunch" to R.drawable.ic_meal_lunch,
        "Dinner" to R.drawable.ic_meal_dinner
    )
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp)
    ) {
        SectionHeader(
            title = "Select a meal",
            subtitle = "Breakfast, lunch, dinner",
            imageRes = R.drawable.ic_diet,
            imageUrl = "https://images.unsplash.com/photo-1543353071-087092ec393a?w=800&q=80&auto=format&fit=crop"
        )
        LazyColumn(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
            items(options) { (label, icon) ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp).clickable { onNext() }) {
                    Row(modifier = Modifier.padding(16.dp)) {
                        Icon(painter = androidx.compose.ui.res.painterResource(id = icon), contentDescription = null, modifier = Modifier.size(20.dp))
                        Text(text = label, modifier = Modifier.padding(start = 12.dp))
                    }
                }
            }
        }
        Button(onClick = onNext, modifier = Modifier.padding(16.dp)) { Text("Log Meal") }
    }
}

@Preview(showBackground = true)
@Composable
private fun MealSelectPreview() {
    HealthAndFitnessTheme { MealSelectScreen(onNext = {}) }
}

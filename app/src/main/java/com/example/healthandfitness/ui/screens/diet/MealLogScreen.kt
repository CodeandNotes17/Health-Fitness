package com.example.healthandfitness.ui.screens.diet

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.healthandfitness.ui.theme.HealthAndFitnessTheme
import com.example.healthandfitness.ui.components.SectionHeader
import com.example.healthandfitness.R

@Composable
fun MealLogScreen(onProgress: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp)
    ) {
        SectionHeader(
            title = "Log your meal",
            subtitle = "Capture calories and macros",
            imageRes = R.drawable.ic_diet,
            imageUrl = "https://images.unsplash.com/photo-1490645935967-10de6ba17061?w=800&q=80&auto=format&fit=crop"
        )
        Button(onClick = onProgress, modifier = Modifier.padding(top = 16.dp)) { Text("Check Progress") }
    }
}

@Preview(showBackground = true)
@Composable
private fun MealLogPreview() {
    HealthAndFitnessTheme { MealLogScreen(onProgress = {}) }
}

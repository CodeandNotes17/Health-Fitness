package com.example.healthandfitness.ui.screens.workout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.healthandfitness.ui.theme.HealthAndFitnessTheme
import com.example.healthandfitness.ui.components.SectionHeader
import com.example.healthandfitness.R

@Composable
fun SessionSummaryScreen(onDiet: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp)
    ) {
        SectionHeader(
            title = "Session summary",
            subtitle = "Great job! Review your stats",
            imageRes = R.drawable.ic_workout
        )
        Button(onClick = onDiet, modifier = Modifier.padding(top = 16.dp)) { Text("Go to Diet") }
    }
}

@Preview(showBackground = true)
@Composable
private fun SessionSummaryPreview() {
    HealthAndFitnessTheme { SessionSummaryScreen(onDiet = {}) }
}

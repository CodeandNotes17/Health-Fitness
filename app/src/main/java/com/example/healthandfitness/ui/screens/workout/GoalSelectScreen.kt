package com.example.healthandfitness.ui.screens.workout

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.healthandfitness.core.sample.SampleData
import com.example.healthandfitness.ui.theme.HealthAndFitnessTheme
import com.example.healthandfitness.ui.components.SectionHeader
import com.example.healthandfitness.R

@Composable
fun GoalSelectScreen(onNext: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        SectionHeader(
            title = "Choose your goal",
            subtitle = "Weight loss, muscle gain, endurance",
            imageRes = R.drawable.ic_workout
        )
        LazyColumn(modifier = Modifier.padding(top = 8.dp)) {
            items(SampleData.goals) { goal ->
                Card(
                    modifier = Modifier
                        .padding(vertical = 6.dp)
                        .clickable { onNext() }
                ) {
                    Text(
                        text = goal,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GoalSelectPreview() {
    HealthAndFitnessTheme { GoalSelectScreen(onNext = {}) }
}

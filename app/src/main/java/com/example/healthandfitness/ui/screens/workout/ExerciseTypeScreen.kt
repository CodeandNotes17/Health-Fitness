package com.example.healthandfitness.ui.screens.workout

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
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
fun ExerciseTypeScreen(onNext: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        SectionHeader(
            title = "Pick exercise type",
            subtitle = "Strength, cardio, HIIT, yoga",
            imageRes = R.drawable.ic_workout
        )
        LazyColumn(modifier = Modifier.padding(top = 8.dp)) {
            items(SampleData.exerciseTypes) { type ->
                Card(
                    modifier = Modifier
                        .padding(vertical = 6.dp)
                        .clickable { onNext() }
                ) {
                    Row(modifier = Modifier.padding(16.dp)) {
                        Icon(painter = androidx.compose.ui.res.painterResource(id = R.drawable.ic_workout), contentDescription = null, modifier = Modifier.size(20.dp))
                        Text(
                            text = type,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(start = 12.dp)
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ExerciseTypePreview() {
    HealthAndFitnessTheme { ExerciseTypeScreen(onNext = {}) }
}

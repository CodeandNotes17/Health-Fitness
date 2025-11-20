package com.example.healthandfitness.ui.screens.progress

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import com.example.healthandfitness.ui.viewmodel.ProgressViewModel
import com.example.healthandfitness.ui.theme.HealthAndFitnessTheme
import com.example.healthandfitness.ui.components.SectionHeader
import com.example.healthandfitness.R

@Composable
fun ProgressOverviewScreen(modifier: Modifier = Modifier) {
    val vm: ProgressViewModel = viewModel()
    val last14 by vm.last14.collectAsState(initial = emptyList())
    LaunchedEffect(Unit) { vm.loadLast14Days() }
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp)
    ) {
        SectionHeader(
            title = "Your progress",
            subtitle = "Daily overview",
            imageRes = R.drawable.ic_progress,
            imageUrl = "https://images.unsplash.com/photo-1517836357463-d25dfeac3438?w=800&q=80&auto=format&fit=crop"
        )

        // Weight trend (placeholder)
        Card(modifier = Modifier.fillMaxWidth().padding(6.dp)) {
            Column(Modifier.padding(16.dp)) {
                Text("Weight trend", style = MaterialTheme.typography.titleLarge)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val heights = listOf(8, 20, 12, 28, 16, 26, 18)
                    heights.forEach { h ->
                        Box(
                            modifier = Modifier
                                .size(width = 12.dp, height = h.dp)
                                .background(MaterialTheme.colorScheme.primary, shape = CircleShape)
                        )
                    }
                }
            }
        }

        // Calories intake (bar chart from logs)
        Card(modifier = Modifier.fillMaxWidth().padding(6.dp)) {
            Column(Modifier.padding(16.dp)) {
                Text("Calories burned", style = MaterialTheme.typography.titleLarge)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    val maxCal = (last14.maxOfOrNull { it.calories } ?: 1).coerceAtLeast(1)
                    last14.forEach { day ->
                        val f = (day.calories / maxCal.toFloat()).coerceIn(0f, 1f)
                        Box(
                            modifier = Modifier
                                .width(14.dp)
                                .height((f * 56).dp)
                                .background(MaterialTheme.colorScheme.secondary)
                        )
                    }
                }
            }
        }

        // Workout completion (14-day completion percent)
        Card(modifier = Modifier.fillMaxWidth().padding(6.dp)) {
            Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.Start) {
                Text("Workout completion", style = MaterialTheme.typography.titleLarge)
                val completed = last14.count { it.workoutCompleted }
                val completion = if (last14.isNotEmpty()) completed / last14.size.toFloat() else 0f
                Text("${(completion * 100).toInt()}%", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(top = 8.dp))
                LinearProgressIndicator(progress = { completion }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp))
            }
        }

        // Highlights
        Card(modifier = Modifier.fillMaxWidth().padding(6.dp)) {
            Column(Modifier.padding(16.dp)) {
                Text("Highlights", style = MaterialTheme.typography.titleLarge)
                Text("7-Day Streak", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 8.dp))
                Text("Most Active Day: Tue", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProgressOverviewPreview() {
    HealthAndFitnessTheme { ProgressOverviewScreen() }
}

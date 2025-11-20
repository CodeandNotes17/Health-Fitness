package com.example.healthandfitness.ui.screens.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.healthandfitness.R
import com.example.healthandfitness.ui.components.SectionHeader
import com.example.healthandfitness.ui.theme.HealthAndFitnessTheme

@Composable
fun PrivacySecurityScreen(modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(16.dp)) {
        SectionHeader(
            title = "Privacy & Security",
            subtitle = "Manage your data & sessions",
            imageRes = R.drawable.ic_settings
        )
        Button(onClick = { /* Clear local cache */ }, modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)) {
            Text("Clear cached data")
        }
        Button(onClick = { /* Sign out */ }, modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)) {
            Text("Sign out of all devices")
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PrivacyPreview() {
    HealthAndFitnessTheme { PrivacySecurityScreen() }
}

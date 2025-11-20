package com.example.healthandfitness.ui.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.healthandfitness.navigation.AppNavHost
import com.example.healthandfitness.ui.theme.HealthAndFitnessTheme

@Preview(showBackground = true, widthDp = 400, heightDp = 800)
@Composable
fun AppScaffoldPreview() {
    HealthAndFitnessTheme {
        AppNavHost()
    }
}

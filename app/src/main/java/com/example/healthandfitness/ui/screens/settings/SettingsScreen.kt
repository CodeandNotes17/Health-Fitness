package com.example.healthandfitness.ui.screens.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.healthandfitness.ui.theme.HealthAndFitnessTheme
import com.example.healthandfitness.ui.components.SectionHeader
import com.example.healthandfitness.R

@Composable
fun SettingsScreen(onNavigate: (String) -> Unit, onLogout: (() -> Unit)? = null, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp)
    ) {
        SectionHeader(
            title = "Settings",
            subtitle = "Preferences and profile",
            imageRes = R.drawable.ic_settings
        )

        val items = listOf(
            Triple("Profile", Icons.Filled.Person, { onNavigate("profile_settings") }),
            Triple("Goals", Icons.Filled.Star, { onNavigate("goals_settings") }),
            Triple("Notifications", Icons.Filled.Notifications, { onNavigate("notifications_settings") }),
            Triple("Privacy & Security", Icons.Filled.PrivacyTip, { onNavigate("privacy_security") })
        )

        items.forEach { (label, icon, onClick) ->
            ListItem(
                headlineContent = { Text(label, style = MaterialTheme.typography.titleLarge) },
                leadingContent = { Icon(icon, contentDescription = null) },
                trailingContent = { Icon(Icons.AutoMirrored.Filled.ArrowForwardIos, contentDescription = null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clickable { onClick.invoke() }
            )
        }

        if (onLogout != null) {
            androidx.compose.material3.Divider(modifier = Modifier.padding(vertical = 8.dp))
            ListItem(
                headlineContent = { Text("Logout", style = MaterialTheme.typography.titleLarge) },
                leadingContent = { Icon(Icons.Filled.Settings, contentDescription = null) },
                trailingContent = { Icon(Icons.AutoMirrored.Filled.ArrowForwardIos, contentDescription = null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clickable { onLogout.invoke() }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreview() {
    HealthAndFitnessTheme { SettingsScreen(onNavigate = {}) }
}

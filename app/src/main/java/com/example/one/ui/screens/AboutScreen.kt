package com.example.one.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.one.R

@Composable
fun AboutScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text("About Us", style = MaterialTheme.typography.headlineLarge)
        
        TeamMemberCard(
            name = "NURUL SALWANI",
            id = "2025173823",
            program = "CS251",
            imageResId = R.drawable.wani
        )

        TeamMemberCard(
            name = "ALYA BATRISYA",
            id = "2025111535",
            program = "CS251",
            imageResId = R.drawable.alya
        )

        TeamMemberCard(
            name = "AZHARIYAH ZUHAIRAH",
            id = "2025177169",
            program = "CS251",
            imageResId = R.drawable.az
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "© 2026 Hazard Report Project",
            style = MaterialTheme.typography.bodyMedium
        )
        
        TextButton(onClick = { /* Handle link click if needed, or just display */ }) {
            Text(
                text = "GitHub: https://github.com/2025173023-arch",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun TeamMemberCard(name: String, id: String, program: String, imageResId: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Image(
                painter = painterResource(id = imageResId),
                contentDescription = name,
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            Column {
                Text(name, style = MaterialTheme.typography.titleMedium)
                Text("Student ID: $id", style = MaterialTheme.typography.bodyMedium)
                Text("Program: $program", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

package com.example.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest

@Composable
fun ProfileScreen(
    navController: NavController,
    onEditClick: () -> Unit
) {
    val context = LocalContext.current
    val repository = remember { ProfileRepository(context) }
    val profile = repository.getProfile()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header с кнопкой редактирования
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Профиль", style = MaterialTheme.typography.headlineMedium)
            IconButton(onClick = onEditClick) {
                Icon(Icons.Default.Edit, contentDescription = "Редактировать")
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Аватар
        if (profile.avatarUri.isNotEmpty()) {
            Image(
                painter = rememberAsyncImagePainter(
                    model = ImageRequest.Builder(context)
                        .data(profile.avatarUri)
                        .crossfade(true)
                        .build()
                ),
                contentDescription = "Аватар",
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text("Фото")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Информация о пользователе
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                ProfileField("ФИО", profile.fullName)
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                ProfileField("Должность", profile.position)
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                ProfileField("Email", profile.email)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Блок с напоминанием
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(4.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (profile.favoritePairTime.isNotEmpty())
                    MaterialTheme.colorScheme.primaryContainer
                else
                    MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Notifications, contentDescription = "Напоминание")
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("Время любимой пары", style = MaterialTheme.typography.titleMedium)
                    if (profile.favoritePairTime.isNotEmpty()) {
                        Text(
                            profile.favoritePairTime,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        Text("Не установлено")
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileField(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.bodySmall)
        Text(if (value.isNotEmpty()) value else "Не указано", style = MaterialTheme.typography.bodyLarge)
    }
}
package com.example.work1.presentation.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.work1.presentation.viewmodel.JokeViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JokeDetailScreen(
    jokeIndex: Int,
    navController: NavHostController,
    viewModel: JokeViewModel
) {
    val jokes by viewModel.jokes.collectAsState()

    val joke = jokes.getOrNull(jokeIndex)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Детали шутки") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    if (joke != null) {
                        IconButton(onClick = {

                        }) {
                            Icon(
                                Icons.Default.Favorite,
                                contentDescription = "В избранное",
                                tint = Color.Red
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->

        if (joke == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("Шутка не найдена")

            }
        } else {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(Color(0xFFFFE0B2)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {

                        Text(
                            text = joke.setup,
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.Black,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        Divider()

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = joke.punchline,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.Black,
                            fontWeight = FontWeight.Bold

                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text("Тип: ${joke.type}")
                Text("ID: ${joke.id}")
            }
        }
    }

    
}
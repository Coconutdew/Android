package com.example.work1.presentation.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.work1.data.preferences.FilterSettings
import com.example.work1.presentation.viewmodel.JokeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterScreen(
    navController: NavHostController,
    viewModel: JokeViewModel
) {
    val currentFilters by viewModel.currentFilters.collectAsState()

    var selectedCategory by remember { mutableStateOf(currentFilters.category) }
    var limit by remember { mutableStateOf(currentFilters.limit.toString()) }
    var searchQuery by remember { mutableStateOf(currentFilters.searchQuery) }

    val categories = listOf("all", "general", "knock-knock", "programming")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Настройки фильтрации") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        viewModel.updateFilters(
                            selectedCategory,
                            limit.toIntOrNull() ?: 12,
                            searchQuery
                        )
                        navController.popBackStack()
                    }) {
                        Icon(Icons.Default.Check, contentDescription = "Применить")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Категория
            OutlinedCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Категория",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    categories.forEach { category ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedCategory = category }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedCategory == category,
                                onClick = { selectedCategory = category }
                            )
                            Text(
                                text = when(category) {
                                    "all" -> "Все"
                                    "general" -> "Общие"
                                    "knock-knock" -> "Стук-стук"
                                    "programming" -> "Программирование"
                                    else -> category
                                },
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                }
            }

            // Лимит шуток
            OutlinedCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Количество шуток",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = limit,
                        onValueChange = {
                            if (it.isEmpty() || it.all { char -> char.isDigit() }) {
                                limit = it
                            }
                        },
                        label = { Text("Максимум шуток") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Поиск
            OutlinedCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Поиск по тексту",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Введите текст для поиска") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Кнопка сброса
            Button(
                onClick = {
                    selectedCategory = "all"
                    limit = "12"
                    searchQuery = ""
                    viewModel.resetFilters()
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Сбросить все фильтры")
            }
        }
    }
}
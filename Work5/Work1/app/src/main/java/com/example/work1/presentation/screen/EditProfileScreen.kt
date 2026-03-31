package com.example.work1.presentation.screen

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.example.work1.data.Profile
import com.example.work1.data.ProfileRepository
import com.example.work1.utils.NotificationHelper
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(navController: NavHostController) {
    val context = LocalContext.current
    val profileRepository = remember { ProfileRepository(context) }

    var profileState by remember { mutableStateOf(profileRepository.getProfile()) }
    var showTimePicker by remember { mutableStateOf(false) }
    var timeError by remember { mutableStateOf<String?>(null) }
    var showImageSourceDialog by remember { mutableStateOf(false) }

    // Фото: временный URI для камеры
    var currentPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var photoFile by remember { mutableStateOf<File?>(null) }

    // Разрешения
    val cameraPermission = Manifest.permission.CAMERA
    val storagePermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_IMAGES
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    var hasCameraPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, cameraPermission) == PackageManager.PERMISSION_GRANTED)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasCameraPermission = permissions[cameraPermission] ?: false
    }

    // Лаунчер для галереи
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            profileState = profileState.copy(avatarUri = it.toString())
        }
    }

    // Лаунчер для камеры
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            currentPhotoUri?.let { uri ->
                profileState = profileState.copy(avatarUri = uri.toString())
            }
        }
        currentPhotoUri = null
        photoFile = null
    }

    // Создание временного файла и получение URI
    fun createImageFile(): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir = context.cacheDir
        return File(storageDir, "JPEG_${timeStamp}_").apply {
            createNewFile()
            photoFile = this
        }
    }

    fun getCameraUri(): Uri? {
        val file = createImageFile()
        return try {
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // Валидация времени
    fun isValidTime(time: String): Boolean {
        val pattern = Regex("^([01]?[0-9]|2[0-3]):[0-5][0-9]$")
        return pattern.matches(time)
    }

    // Сохранение
    fun saveProfile() {
        if (profileState.reminderTime.isNotEmpty() && !isValidTime(profileState.reminderTime)) {
            timeError = "Неверный формат времени. Используйте HH:MM"
            return
        }
        timeError = null
        profileRepository.saveProfile(profileState)

        if (profileState.reminderTime.isNotEmpty() && profileState.fullName.isNotEmpty()) {
            NotificationHelper.sendReminderNotification(context, profileState.fullName)
        }

        navController.popBackStack()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Редактирование профиля") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    TextButton(onClick = { saveProfile() }) {
                        Text("Готово")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Аватар с возможностью редактирования
            Box(contentAlignment = Alignment.TopEnd) {
                if (profileState.avatarUri.isNotEmpty()) {
                    Image(
                        painter = rememberAsyncImagePainter(
                            model = ImageRequest.Builder(context)
                                .data(profileState.avatarUri)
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
                        Text("Нет фото")
                    }
                }
                FloatingActionButton(
                    onClick = { showImageSourceDialog = true },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = "Изменить фото")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Поля ввода
            OutlinedTextField(
                value = profileState.fullName,
                onValueChange = { profileState = profileState.copy(fullName = it) },
                label = { Text("ФИО") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = profileState.position,
                onValueChange = { profileState = profileState.copy(position = it) },
                label = { Text("Должность") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = profileState.email,
                onValueChange = { profileState = profileState.copy(email = it) },
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Email)
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = profileState.resumeUrl,
                onValueChange = { profileState = profileState.copy(resumeUrl = it) },
                label = { Text("Ссылка на резюме") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = profileState.reminderTime,
                onValueChange = {
                    profileState = profileState.copy(reminderTime = it)
                    timeError = null
                },
                label = { Text("Время любимой пары") },
                placeholder = { Text("HH:MM") },
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    IconButton(onClick = { showTimePicker = true }) {
                        Icon(Icons.Default.AccessTime, contentDescription = "Выбрать время")
                    }
                },
                isError = timeError != null,
                supportingText = {
                    if (timeError != null) Text(text = timeError!!, color = MaterialTheme.colorScheme.error)
                }
            )
        }
    }

    // Диалог выбора времени
    if (showTimePicker) {
        TimePickerDialog(
            onDismiss = { showTimePicker = false },
            onTimeSelected = { hour, minute ->
                profileState = profileState.copy(reminderTime = String.format("%02d:%02d", hour, minute))
                showTimePicker = false
            }
        )
    }

    // Диалог выбора источника фото
    if (showImageSourceDialog) {
        AlertDialog(
            onDismissRequest = { showImageSourceDialog = false },
            title = { Text("Выберите источник") },
            text = { Text("Откуда загрузить фото?") },
            confirmButton = {
                Button(onClick = {
                    showImageSourceDialog = false
                    galleryLauncher.launch("image/*")
                }) {
                    Text("Галерея")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showImageSourceDialog = false
                    if (hasCameraPermission) {
                        val uri = getCameraUri()
                        currentPhotoUri = uri
                        uri?.let { cameraLauncher.launch(it) }
                    } else {
                        permissionLauncher.launch(arrayOf(cameraPermission, storagePermission))
                    }
                }) {
                    Text("Камера")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerDialog(
    onDismiss: () -> Unit,
    onTimeSelected: (hour: Int, minute: Int) -> Unit
) {
    val timePickerState = rememberTimePickerState(is24Hour = true)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Выберите время") },
        text = { TimePicker(state = timePickerState, modifier = Modifier.fillMaxWidth()) },
        confirmButton = {
            Button(onClick = { onTimeSelected(timePickerState.hour, timePickerState.minute) }) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}
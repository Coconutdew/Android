package com.example.work1.presentation.screen

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.example.work1.data.Profile
import com.example.work1.domain.usecase.repository.ProfileRepository
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(navController: NavHostController) {
    val context = LocalContext.current
    val profileRepository = remember { ProfileRepository(context) }
    val lifecycleOwner = LocalLifecycleOwner.current

    var profileState by remember {
        mutableStateOf(profileRepository.getProfile())
    }

    var showImageSourceDialog by remember { mutableStateOf(false) }

    // Состояние для фото с камеры
    var currentPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var photoFile by remember { mutableStateOf<File?>(null) }

    // Запрос разрешений
    val cameraPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.CAMERA
    } else {
        Manifest.permission.CAMERA
    }

    val storagePermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_IMAGES
    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        Manifest.permission.READ_EXTERNAL_STORAGE
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    var hasCameraPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, cameraPermission) == PackageManager.PERMISSION_GRANTED)
    }

    var hasStoragePermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, storagePermission) == PackageManager.PERMISSION_GRANTED
        )
    }

    // Лаунчер для запроса разрешений
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasCameraPermission = permissions[cameraPermission] ?: false
        hasStoragePermission = permissions[storagePermission] ?: false
    }

    // Лаунчер для выбора фото из галереи
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            profileState = profileState.copy(avatarUri = it.toString())
        }
    }

    // Лаунчер для фото с камеры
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

    // Создание временного файла для фото
    fun createImageFile(): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir = context.cacheDir
        return File(storageDir, "JPEG_${timeStamp}_").apply {
            createNewFile()
            photoFile = this
        }
    }

    // Получение URI для фото с камеры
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

    // Обработка выбора камеры
    fun takePhoto() {
        val uri = getCameraUri()
        currentPhotoUri = uri
        uri?.let {
            cameraLauncher.launch(it)
        }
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
                    TextButton(onClick = {
                        profileRepository.saveProfile(profileState)
                        navController.popBackStack()
                    }) {
                        Text("Готово")
                    }
                }
            )
        }
    ) { paddingValues ->
        EditProfileContent(
            profileState = profileState,
            onProfileChange = { profileState = it },
            onShowImageDialog = { showImageSourceDialog = true },
            paddingValues = paddingValues
        )

        if (showImageSourceDialog) {
            ImageSourceDialog(
                onDismiss = { showImageSourceDialog = false },
                onGallerySelected = {
                    showImageSourceDialog = false
                    if (hasStoragePermission) {
                        galleryLauncher.launch("image/*")
                    } else {
                        permissionLauncher.launch(arrayOf(storagePermission))
                    }
                },
                onCameraSelected = {
                    showImageSourceDialog = false
                    if (hasCameraPermission) {
                        takePhoto()
                    } else {
                        permissionLauncher.launch(arrayOf(cameraPermission))
                    }
                }
            )
        }
    }
}

@Composable
private fun EditProfileContent(
    profileState: Profile,
    onProfileChange: (Profile) -> Unit,
    onShowImageDialog: () -> Unit,
    paddingValues: PaddingValues
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        EditableAvatar(
            avatarUri = profileState.avatarUri,
            onEditClick = onShowImageDialog
        )

        Spacer(modifier = Modifier.height(32.dp))

        ProfileForm(profileState, onProfileChange)
    }
}

@Composable
private fun EditableAvatar(avatarUri: String, onEditClick: () -> Unit) {
    Box(modifier = Modifier.wrapContentSize()) {
        if (avatarUri.isNotEmpty()) {
            Image(
                painter = rememberAsyncImagePainter(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(avatarUri)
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
                Text("Добавить фото")
            }
        }

        FloatingActionButton(
            onClick = onEditClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(36.dp)
        ) {
            Icon(Icons.Default.Edit, contentDescription = "Изменить фото")
        }
    }
}

@Composable
private fun ProfileForm(profileState: Profile, onProfileChange: (Profile) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        listOf(
            "ФИО" to profileState.fullName,
            "Должность" to profileState.position,
            "Email" to profileState.email,
            "Ссылка на резюме" to profileState.resumeUrl
        ).forEachIndexed { index, (label, value) ->
            if (index > 0) {
                Spacer(modifier = Modifier.height(16.dp))
            }

            OutlinedTextField(
                value = value,
                onValueChange = { newValue ->
                    val updatedProfile = when (label) {
                        "ФИО" -> profileState.copy(fullName = newValue)
                        "Должность" -> profileState.copy(position = newValue)
                        "Email" -> profileState.copy(email = newValue)
                        "Ссылка на резюме" -> profileState.copy(resumeUrl = newValue)
                        else -> profileState
                    }
                    onProfileChange(updatedProfile)
                },
                label = { Text(label) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = label != "Ссылка на резюме"
            )
        }
    }
}

@Composable
private fun ImageSourceDialog(
    onDismiss: () -> Unit,
    onGallerySelected: () -> Unit,
    onCameraSelected: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Выберите источник") },
        text = { Text("Откуда хотите загрузить фото?") },
        confirmButton = {
            Button(onClick = onGallerySelected) {
                Text("Галерея")
            }
        },
        dismissButton = {
            TextButton(onClick = onCameraSelected) {
                Text("Камера")
            }
        }
    )
}
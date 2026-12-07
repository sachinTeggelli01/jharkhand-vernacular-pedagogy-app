package com.teamlearner.vernacularapp.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.teamlearner.vernacularapp.data.repository.OfflineRepository
import com.teamlearner.vernacularapp.model.SupportedLanguage
import com.teamlearner.vernacularapp.ui.components.BouncyKidButton
import com.teamlearner.vernacularapp.ui.components.OfflineShieldBadge
import com.teamlearner.vernacularapp.ui.theme.CrispWhite
import com.teamlearner.vernacularapp.ui.theme.DangerContainer
import com.teamlearner.vernacularapp.ui.theme.DangerRed
import com.teamlearner.vernacularapp.ui.theme.DeepForestTeal
import com.teamlearner.vernacularapp.ui.theme.EmeraldDark
import com.teamlearner.vernacularapp.ui.theme.EmeraldSoft
import com.teamlearner.vernacularapp.ui.theme.GoldenSand
import com.teamlearner.vernacularapp.ui.theme.InkPrimary
import com.teamlearner.vernacularapp.ui.theme.InkSecondary
import com.teamlearner.vernacularapp.ui.theme.MarigoldSun
import com.teamlearner.vernacularapp.ui.theme.SalLeafEmerald
import com.teamlearner.vernacularapp.ui.theme.SoftWarmCream
import com.teamlearner.vernacularapp.ui.theme.TerracottaCoral
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextbookScannerScreen(
    onBack: () -> Unit,
    onSendToWorksheet: (String, SupportedLanguage) -> Unit,
    onSendToTranslate: (String, SupportedLanguage) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val repository = remember { OfflineRepository.getInstance(context) }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var isScanning by remember { mutableStateOf(false) }
    var scannedText by remember { mutableStateOf("") }
    var detectedLang by remember { mutableStateOf(SupportedLanguage.HINDI) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        hasCameraPermission = it
    }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            scope.launch {
                isScanning = true
                errorMessage = null
                repository.scanTextbookUri(uri)
                    .onSuccess { res ->
                        if (res.extractedText.isBlank()) {
                            errorMessage = "No Hindi or English text detected. Try a brighter textbook photo!"
                        } else {
                            scannedText = res.extractedText
                            detectedLang = res.detectedLanguage
                        }
                    }
                    .onFailure { errorMessage = it.message ?: "Could not scan photo." }
                isScanning = false
            }
        }
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    fun snapPage() {
        val capture = imageCapture ?: return
        if (isScanning) return
        isScanning = true
        errorMessage = null
        capture.takePicture(
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    val bmp = runCatching { image.toBitmap() }.getOrNull()
                    val rot = image.imageInfo.rotationDegrees
                    image.close()
                    if (bmp == null) {
                        isScanning = false
                        errorMessage = "Could not capture photo — try again!"
                        return
                    }
                    scope.launch {
                        repository.scanTextbookBitmap(bmp, rot)
                            .onSuccess { res ->
                                if (res.extractedText.isBlank()) {
                                    errorMessage = "Hold steady over printed Hindi or English text and try again!"
                                } else {
                                    scannedText = res.extractedText
                                    detectedLang = res.detectedLanguage
                                }
                            }
                            .onFailure { errorMessage = it.message ?: "Offline OCR failed." }
                        isScanning = false
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    isScanning = false
                    errorMessage = exception.message ?: "Camera error."
                }
            }
        )
    }

    Scaffold(
        containerColor = SoftWarmCream,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CrispWhite),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Column {
                        Text("Offline Textbook Scanner 📸", style = MaterialTheme.typography.titleLarge, color = DeepForestTeal)
                        Text("CameraX + ML Kit Devanagari & Latin OCR", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OfflineShieldBadge(label = "Snap Any Hindi/English Book → Santali, Ho & Mundari Sheet")

            if (scannedText.isBlank()) {
                if (hasCameraPermission) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(310.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color.Black)
                    ) {
                        AndroidView(
                            factory = { ctx ->
                                val previewView = PreviewView(ctx)
                                val providerFuture = ProcessCameraProvider.getInstance(ctx)
                                providerFuture.addListener({
                                    val provider = providerFuture.get()
                                    val preview = Preview.Builder().build().also {
                                        it.surfaceProvider = previewView.surfaceProvider
                                    }
                                    val cap = ImageCapture.Builder()
                                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                                        .build()
                                    imageCapture = cap
                                    runCatching {
                                        provider.unbindAll()
                                        provider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, cap)
                                    }
                                }, ContextCompat.getMainExecutor(ctx))
                                previewView
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp)
                                .border(2.dp, MarigoldSun.copy(alpha = 0.85f), RoundedCornerShape(18.dp))
                        )
                        if (isScanning) {
                            Box(
                                modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(color = MarigoldSun)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Reading textbook offline...", color = CrispWhite, style = MaterialTheme.typography.titleMedium)
                                }
                            }
                        }
                    }

                    BouncyKidButton(
                        label = if (isScanning) "Scanning..." else "Snap Textbook Page",
                        emoji = "📸",
                        containerColor = TerracottaCoral,
                        enabled = !isScanning,
                        onClick = { snapPage() },
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = GoldenSand)
                    ) {
                        Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("📷", fontSize = 40.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Allow camera access to scan textbook pages offline.", style = MaterialTheme.typography.bodyLarge, color = InkPrimary)
                            Spacer(modifier = Modifier.height(12.dp))
                            BouncyKidButton(
                                label = "Allow Camera",
                                containerColor = DeepForestTeal,
                                onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                OutlinedButton(
                    enabled = !isScanning,
                    onClick = { galleryLauncher.launch("image/*") },
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = DeepForestTeal)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Or Pick Textbook Photo from Gallery")
                }

                errorMessage?.let { err ->
                    Surface(shape = RoundedCornerShape(16.dp), color = DangerContainer) {
                        Text(err, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium, color = DangerRed)
                    }
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = CrispWhite),
                    border = BorderStroke(1.5.dp, SalLeafEmerald)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Extracted Text ✨", style = MaterialTheme.typography.titleLarge, color = DeepForestTeal)
                            Surface(shape = RoundedCornerShape(50), color = EmeraldSoft) {
                                Text(
                                    text = detectedLang.nativeDevanagariName,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldDark
                                )
                            }
                        }
                        OutlinedTextField(
                            value = scannedText,
                            onValueChange = { scannedText = it },
                            minLines = 5,
                            maxLines = 10,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        BouncyKidButton(
                            label = "Make Bilingual Worksheet",
                            emoji = "📝",
                            containerColor = TerracottaCoral,
                            onClick = { onSendToWorksheet(scannedText, detectedLang) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        BouncyKidButton(
                            label = "Translate & Listen",
                            emoji = "🗣️",
                            containerColor = SalLeafEmerald,
                            onClick = { onSendToTranslate(scannedText, detectedLang) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedButton(onClick = { scannedText = "" }, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                            Text("Scan Another Page")
                        }
                    }
                }
            }
        }
    }
}

package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.provider.Settings
import android.util.Log
import android.view.ViewGroup
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.example.R
import com.example.model.DailyGoldRates
import com.example.model.GoldScanResult
import com.example.model.KaratPurity
import com.example.ui.components.KaratBadgeChip
import com.example.ui.theme.LocalGoldColors
import com.example.ui.theme.NumericTextStyle
import com.example.util.formatPkr
import com.example.util.formatTolaDecimal
import com.example.viewmodel.ScannerUiState
import java.io.File
import kotlin.math.roundToInt

private const val TAG = "ScannerScreen"

@Composable
fun ScannerScreen(
    scannerState: ScannerUiState,
    rates: DailyGoldRates?,
    onScanBitmap: (Bitmap, String) -> Unit,
    onPickImageUri: (Uri, String) -> Unit,
    onClearResult: () -> Unit,
    onOpenDensityTester: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var targetMode by remember { mutableStateOf("Auto (24K / 21K)") }
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionDeniedOnce by remember { mutableStateOf(false) }
    var pendingCaptureUri by remember { mutableStateOf<Uri?>(null) }

    // Re-check camera permission whenever returning from system settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasCameraPermission = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (!granted) {
            permissionDeniedOnce = true
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPickImageUri(uri, targetMode)
        }
    }

    val nativeCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCaptureUri
        if (success && uri != null) {
            onPickImageUri(uri, targetMode)
        }
    }

    fun launchNativeCamera() {
        runCatching {
            val uri = createTempCaptureUri(context)
            pendingCaptureUri = uri
            nativeCameraLauncher.launch(uri)
        }.onFailure { e ->
            Log.e(TAG, "Unable to launch native camera app", e)
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 700.dp

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("scanner_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                ScanModeHeader(
                    targetMode = targetMode,
                    onSelectMode = { targetMode = it }
                )
            }

            if (isWide) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        CameraAndPickerSection(
                            hasCameraPermission = hasCameraPermission,
                            permissionDeniedOnce = permissionDeniedOnce,
                            isAnalyzing = scannerState is ScannerUiState.Analyzing,
                            onRequestCameraPermission = {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            },
                            onOpenAppSettings = {
                                val intent = Intent(
                                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    Uri.fromParts("package", context.packageName, null)
                                )
                                context.startActivity(intent)
                            },
                            onCaptureBitmap = { bmp -> onScanBitmap(bmp, targetMode) },
                            onLaunchSystemCamera = ::launchNativeCamera,
                            onOpenGallery = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.weight(1.1f)
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            ScannerOutputPanel(
                                scannerState = scannerState,
                                rates = rates,
                                onClearResult = onClearResult,
                                onOpenDensityTester = onOpenDensityTester,
                                onTestReferenceSample = {
                                    val bmp = BitmapFactory.decodeResource(context.resources, R.drawable.img_karat_guide)
                                    if (bmp != null) onScanBitmap(bmp, targetMode)
                                }
                            )
                        }
                    }
                }
            } else {
                item {
                    CameraAndPickerSection(
                        hasCameraPermission = hasCameraPermission,
                        permissionDeniedOnce = permissionDeniedOnce,
                        isAnalyzing = scannerState is ScannerUiState.Analyzing,
                        onRequestCameraPermission = {
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        },
                        onOpenAppSettings = {
                            val intent = Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.fromParts("package", context.packageName, null)
                            )
                            context.startActivity(intent)
                        },
                        onCaptureBitmap = { bmp -> onScanBitmap(bmp, targetMode) },
                        onLaunchSystemCamera = ::launchNativeCamera,
                        onOpenGallery = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    )
                }

                item {
                    ScannerOutputPanel(
                        scannerState = scannerState,
                        rates = rates,
                        onClearResult = onClearResult,
                        onOpenDensityTester = onOpenDensityTester,
                        onTestReferenceSample = {
                            val bmp = BitmapFactory.decodeResource(context.resources, R.drawable.img_karat_guide)
                            if (bmp != null) onScanBitmap(bmp, targetMode)
                        }
                    )
                }
            }

            item {
                OpticalScannerNoticeCard()
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun ScanModeHeader(
    targetMode: String,
    onSelectMode: (String) -> Unit
) {
    val modes = listOf("Auto (24K / 21K)", "24K vs 21K Compare", "22K / 18K Jewelry")
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "24K & 21K Gold Scanner",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Frame gold bars, coins, or jewelry in clear neutral light to inspect karat tone and estimate live PKR value.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            modes.forEach { mode ->
                FilterChip(
                    selected = targetMode == mode,
                    onClick = { onSelectMode(mode) },
                    label = { Text(mode, maxLines = 1) },
                    modifier = Modifier.testTag("scan_mode_${mode.hashCode()}")
                )
            }
        }
    }
}

@Composable
private fun CameraAndPickerSection(
    hasCameraPermission: Boolean,
    permissionDeniedOnce: Boolean,
    isAnalyzing: Boolean,
    onRequestCameraPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onCaptureBitmap: (Bitmap) -> Unit,
    onLaunchSystemCamera: () -> Unit,
    onOpenGallery: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var flashEnabled by remember { mutableStateOf(false) }
    var useFrontCamera by remember { mutableStateOf(false) }
    var hasMultipleCameras by remember { mutableStateOf(false) }
    var hasFlash by remember { mutableStateOf(false) }
    var cameraControlRef by remember { mutableStateOf<Camera?>(null) }
    var imageCaptureRef by remember { mutableStateOf<ImageCapture?>(null) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var isCameraReady by remember { mutableStateOf(false) }

    Card(
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            if (hasCameraPermission) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)
                        .clip(MaterialTheme.shapes.large)
                        .background(Color.Black)
                ) {
                    val previewView = remember {
                        PreviewView(context).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            // COMPATIBLE uses TextureView so Compose LazyColumn/Crossfade never clips or blanks out
                            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                            scaleType = PreviewView.ScaleType.FILL_CENTER
                        }
                    }

                    DisposableEffect(lifecycleOwner, useFrontCamera) {
                        var disposed = false
                        cameraError = null
                        isCameraReady = false
                        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
                        val executor = ContextCompat.getMainExecutor(context)

                        val listener = Runnable {
                            if (disposed) return@Runnable
                            try {
                                val cameraProvider = cameraProviderFuture.get()
                                val hasBack = cameraProvider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)
                                val hasFront = cameraProvider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)
                                hasMultipleCameras = hasBack && hasFront

                                val selector = when {
                                    useFrontCamera && hasFront -> CameraSelector.DEFAULT_FRONT_CAMERA
                                    hasBack -> CameraSelector.DEFAULT_BACK_CAMERA
                                    hasFront -> CameraSelector.DEFAULT_FRONT_CAMERA
                                    else -> {
                                        cameraError = "No camera hardware detected on this device. Use System Camera or Gallery below."
                                        return@Runnable
                                    }
                                }

                                val preview = Preview.Builder().build().also {
                                    it.surfaceProvider = previewView.surfaceProvider
                                }
                                val capture = ImageCapture.Builder()
                                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                                    .build()
                                imageCaptureRef = capture

                                cameraProvider.unbindAll()
                                val camera = cameraProvider.bindToLifecycle(
                                    lifecycleOwner,
                                    selector,
                                    preview,
                                    capture
                                )
                                cameraControlRef = camera
                                hasFlash = camera.cameraInfo.hasFlashUnit()
                                flashEnabled = false
                                isCameraReady = true
                            } catch (e: Exception) {
                                Log.e(TAG, "CameraX bind failed", e)
                                cameraError = e.localizedMessage
                                    ?: "Unable to start live camera preview. Use System Camera or Gallery below."
                            }
                        }

                        cameraProviderFuture.addListener(listener, executor)
                        onDispose {
                            disposed = true
                            runCatching {
                                if (cameraProviderFuture.isDone) {
                                    cameraProviderFuture.get().unbindAll()
                                }
                            }
                        }
                    }

                    if (cameraError == null) {
                        AndroidView(
                            factory = { previewView },
                            modifier = Modifier.fillMaxSize()
                        )

                        // Gold Inspection Reticle Overlay
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(180.dp)
                                .border(
                                    width = 2.dp,
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                                    shape = RoundedCornerShape(18.dp)
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CenterFocusStrong,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .size(32.dp)
                            )
                        }

                        // Camera Switch & Flash Controls
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (hasMultipleCameras) {
                                Surface(shape = CircleShape, color = Color(0x88000000)) {
                                    IconButton(
                                        onClick = { useFrontCamera = !useFrontCamera },
                                        modifier = Modifier.testTag("switch_camera_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Cameraswitch,
                                            contentDescription = "Switch camera",
                                            tint = Color.White
                                        )
                                    }
                                }
                            }
                            if (hasFlash) {
                                Surface(shape = CircleShape, color = Color(0x88000000)) {
                                    IconButton(
                                        onClick = {
                                            flashEnabled = !flashEnabled
                                            cameraControlRef?.cameraControl?.enableTorch(flashEnabled)
                                        },
                                        modifier = Modifier.testTag("toggle_flash_button")
                                    ) {
                                        Icon(
                                            imageVector = if (flashEnabled) Icons.Filled.FlashOn else Icons.Filled.FlashOff,
                                            contentDescription = stringResource(id = R.string.cd_toggle_flash),
                                            tint = Color.White
                                        )
                                    }
                                }
                            }
                        }

                        if (!isCameraReady) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(0xAA000000)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Starting camera...", color = Color.White)
                                }
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFF1A1610))
                                .padding(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Filled.Warning,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(34.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = cameraError ?: "Camera unavailable",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFEAE2D3),
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                OutlinedButton(onClick = onLaunchSystemCamera) {
                                    Icon(
                                        imageVector = Icons.Filled.PhotoCamera,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Use System Camera")
                                }
                            }
                        }
                    }

                    if (isAnalyzing) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0x99000000)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Analyzing gold spectrum...", color = Color.White)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            val capture = imageCaptureRef
                            if (capture == null || !isCameraReady) {
                                onLaunchSystemCamera()
                                return@Button
                            }
                            capture.takePicture(
                                ContextCompat.getMainExecutor(context),
                                object : ImageCapture.OnImageCapturedCallback() {
                                    override fun onCaptureSuccess(image: ImageProxy) {
                                        val bmp = imageProxyToBitmap(image)
                                        image.close()
                                        if (bmp != null) {
                                            onCaptureBitmap(bmp)
                                        } else {
                                            cameraError = "Captured frame was empty. Try System Camera or Gallery."
                                        }
                                    }

                                    override fun onError(exception: ImageCaptureException) {
                                        Log.e(TAG, "Capture failed", exception)
                                        cameraError = exception.localizedMessage
                                            ?: "Capture failed. Try System Camera or Gallery."
                                    }
                                }
                            )
                        },
                        enabled = !isAnalyzing,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("capture_gold_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CameraAlt,
                            contentDescription = stringResource(id = R.string.cd_camera_capture),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (cameraError == null) "Scan Now" else "System Cam")
                    }

                    OutlinedButton(
                        onClick = onOpenGallery,
                        enabled = !isAnalyzing,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pick_gallery_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PhotoLibrary,
                            contentDescription = stringResource(id = R.string.cd_pick_gallery),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("From Gallery")
                    }
                }
            } else {
                // Permission not granted yet -> offer Camera permission, System Camera fallback, & Zero-Permission Photo Picker
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 10f)
                        .clip(MaterialTheme.shapes.large)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_karat_guide),
                        contentDescription = stringResource(id = R.string.cd_karat_guide),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xB8120E09))
                            .padding(18.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Filled.CameraAlt,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (permissionDeniedOnce) "Camera Permission Needed" else "Live Camera or Gallery Photo",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (permissionDeniedOnce) {
                                    "Allow Camera in App Settings, or use System Camera / Pick Photo without permission."
                                } else {
                                    "Grant camera access to scan 24K & 21K gold live, or pick any photo without camera permission."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFDCD3C0),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            if (permissionDeniedOnce) onOpenAppSettings() else onRequestCameraPermission()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("enable_camera_button")
                    ) {
                        Icon(
                            imageVector = if (permissionDeniedOnce) Icons.Filled.Settings else Icons.Filled.CameraAlt,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (permissionDeniedOnce) "App Settings" else "Enable Camera")
                    }

                    OutlinedButton(
                        onClick = onOpenGallery,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pick_gallery_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PhotoLibrary,
                            contentDescription = stringResource(id = R.string.cd_pick_gallery),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Pick Photo")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onLaunchSystemCamera,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("system_camera_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.PhotoCamera,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Open System Camera App")
                }
            }
        }
    }
}

@Composable
private fun ScannerOutputPanel(
    scannerState: ScannerUiState,
    rates: DailyGoldRates?,
    onClearResult: () -> Unit,
    onOpenDensityTester: () -> Unit,
    onTestReferenceSample: () -> Unit
) {
    when (scannerState) {
        is ScannerUiState.Idle -> {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "24K vs 21K Visual Benchmark",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "• 24K (999): Deep saturated golden-yellow, soft edges, high luster.\n" +
                            "• 21K (875): Warm amber-yellow Pakistani bridal tone with firmer setting.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onTestReferenceSample,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("test_sample_scan_button")
                        ) {
                            Text("Test Sample Photo")
                        }
                        OutlinedButton(
                            onClick = onOpenDensityTester,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_density_from_scanner")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Science,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Water Density Test")
                        }
                    }
                }
            }
        }

        is ScannerUiState.Analyzing -> {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Inspecting gold hue, saturation & luster...")
                }
            }
        }

        is ScannerUiState.Error -> {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = scannerState.message,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(onClick = onClearResult) { Text("Dismiss") }
                }
            }
        }

        is ScannerUiState.Result -> {
            ScanResultDetailCard(
                scan = scannerState.scan,
                rates = rates,
                onRescan = onClearResult,
                onOpenDensityTester = onOpenDensityTester
            )
        }
    }
}

@Composable
private fun ScanResultDetailCard(
    scan: GoldScanResult,
    rates: DailyGoldRates?,
    onRescan: () -> Unit,
    onOpenDensityTester: () -> Unit
) {
    val goldColors = LocalGoldColors.current
    var weightGramsInput by remember(scan.timestampMillis) { mutableStateOf("11.66") }
    val parsedGrams = weightGramsInput.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val ratePerGram = rates?.ratePerGram(scan.detectedKarat) ?: 0.0
    val estimatedPkr = parsedGrams * ratePerGram

    Card(
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(
            1.5.dp,
            if (scan.isGoldDetected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("scan_result_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (scan.isGoldDetected) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                        contentDescription = null,
                        tint = if (scan.isGoldDetected) goldColors.bullish else MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (scan.isGoldDetected) scan.detectedKarat.label else "Low Gold Signal",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                if (scan.isGoldDetected) {
                    KaratBadgeChip(karat = scan.detectedKarat, selected = true)
                }
            }

            if (scan.imageUriString != null) {
                AsyncImage(
                    model = scan.imageUriString,
                    contentDescription = "Scanned gold item",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(MaterialTheme.shapes.medium)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Optical Match Confidence",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${scan.confidencePercent}%",
                        style = NumericTextStyle.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                LinearProgressIndicator(
                    progress = { (scan.confidencePercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TelemetryPill("Coverage", "${scan.goldCoveragePercent}%", Modifier.weight(1f))
                TelemetryPill("Hue Tone", "${scan.warmthHueDegrees.roundToInt()}°", Modifier.weight(1f))
                TelemetryPill("Luster", "${scan.lusterScore}/100", Modifier.weight(1f))
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Hallmark Check: ${scan.hallmarkHint}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = scan.analysisSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (scan.isGoldDetected && rates != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Instant PKR Valuation (${scan.detectedKarat.shortLabel})",
                            style = MaterialTheme.typography.labelLarge
                        )
                        OutlinedTextField(
                            value = weightGramsInput,
                            onValueChange = { weightGramsInput = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text("Item Weight (grams)") },
                            supportingText = { Text(formatTolaDecimal(parsedGrams)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("scan_weight_input")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Estimated Value:",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = formatPkr(estimatedPkr),
                                style = NumericTextStyle.copy(
                                    fontSize = MaterialTheme.typography.titleLarge.fontSize,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onRescan,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New Scan")
                }
                Button(
                    onClick = onOpenDensityTester,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Science, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Verify Density")
                }
            }
        }
    }
}

@Composable
private fun TelemetryPill(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = NumericTextStyle.copy(
                    fontSize = MaterialTheme.typography.labelLarge.fontSize,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

@Composable
private fun OpticalScannerNoticeCard() {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = stringResource(id = R.string.scanner_notice_title),
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(id = R.string.scanner_notice_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun imageProxyToBitmap(image: ImageProxy): Bitmap? {
    return try {
        val raw = image.toBitmap()
        val rotation = image.imageInfo.rotationDegrees
        if (rotation != 0) {
            val matrix = Matrix().apply { postRotate(rotation.toFloat()) }
            Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
        } else {
            raw
        }
    } catch (e: Exception) {
        Log.e(TAG, "Failed converting ImageProxy to Bitmap", e)
        null
    }
}

private fun createTempCaptureUri(context: Context): Uri {
    val capturesDir = File(context.cacheDir, "captures").apply { mkdirs() }
    val photoFile = File.createTempFile("gold_scan_", ".jpg", capturesDir)
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        photoFile
    )
}

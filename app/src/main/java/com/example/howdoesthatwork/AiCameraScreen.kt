package com.example.howdoesthatwork

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import kotlinx.coroutines.launch

/**
 * CameraX flow that captures a preview frame, asks Gemini to identify the object, and lets the
 * learner confirm or correct the result before opening the generated disassembly guide.
 *
 * Camera permission is requested only from this screen. [onGuideReady] is invoked only after the
 * learner accepts an identification or a corrected guide has been generated.
 */
@Composable
fun AiCameraScreen(
    modifier: Modifier = Modifier,
    client: GeminiGuideClient,
    onBack: () -> Unit,
    onGuideReady: (GeneratedGuide) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    var permissionGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var previewView by remember { mutableStateOf<PreviewView?>(null) }
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var guide by remember { mutableStateOf<GeneratedGuide?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var correcting by remember { mutableStateOf(false) }
    var correction by remember { mutableStateOf("") }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> permissionGranted = granted }

    fun analyze(bitmap: Bitmap, correctedName: String? = null) {
        isLoading = true
        errorMessage = null
        scope.launch {
            val result = if (correctedName.isNullOrBlank()) {
                client.identifyAndGenerate(bitmap)
            } else {
                client.regenerateForCorrection(correctedName, bitmap)
            }
            isLoading = false
            result.onSuccess {
                guide = it
                correcting = false
            }.onFailure {
                errorMessage = it.message ?: "Gemini could not analyze this object."
            }
        }
    }

    Column(modifier.fillMaxSize().background(Paper)) {
        AiFlowHeader("SCAN AN OBJECT", onBack)
        when {
            !permissionGranted -> PermissionPanel(
                onRequest = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                modifier = Modifier.weight(1f),
            )
            capturedBitmap == null -> {
                Box(Modifier.weight(1f).fillMaxWidth().background(Color.Black)) {
                    AndroidView(
                        factory = { viewContext ->
                            PreviewView(viewContext).also { view ->
                                view.scaleType = PreviewView.ScaleType.FILL_CENTER
                                previewView = view
                                val providerFuture = ProcessCameraProvider.getInstance(viewContext)
                                providerFuture.addListener({
                                    val provider = providerFuture.get()
                                    val preview = Preview.Builder().build().also {
                                        it.surfaceProvider = view.surfaceProvider
                                    }
                                    provider.unbindAll()
                                    provider.bindToLifecycle(
                                        lifecycleOwner,
                                        CameraSelector.DEFAULT_BACK_CAMERA,
                                        preview,
                                    )
                                }, ContextCompat.getMainExecutor(viewContext))
                            }
                        },
                        modifier = Modifier.fillMaxSize(),
                    )
                    Column(
                        Modifier.align(Alignment.TopCenter).padding(20.dp)
                            .background(Color.Black.copy(alpha = .55f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("Center one object in the frame", color = Color.White, fontWeight = FontWeight.Bold)
                        Text("Gemini will identify it and build a guide", color = Color.White.copy(alpha = .8f), fontSize = 12.sp)
                    }
                    Button(
                        onClick = {
                            val bitmap = previewView?.bitmap
                            if (bitmap == null) {
                                errorMessage = "The camera is still warming up. Try again."
                            } else {
                                capturedBitmap = bitmap
                                analyze(bitmap)
                            }
                        },
                        modifier = Modifier.align(Alignment.BottomCenter).padding(28.dp)
                            .size(78.dp),
                        shape = RoundedCornerShape(39.dp),
                        contentPadding = PaddingValues(0.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                    ) {
                        Box(
                            Modifier.size(58.dp).background(Green, RoundedCornerShape(29.dp))
                        )
                    }
                }
                errorMessage?.let {
                    Text(it, color = Red, modifier = Modifier.padding(16.dp))
                }
            }
            else -> {
                val bitmap = capturedBitmap!!
                Column(
                    Modifier.weight(1f).verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Captured object",
                        modifier = Modifier.fillMaxWidth().height(250.dp)
                            .background(Stage, RoundedCornerShape(14.dp)),
                        contentScale = ContentScale.Crop,
                    )
                    if (isLoading) {
                        Column(
                            Modifier.fillMaxWidth().padding(vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            CircularProgressIndicator(color = Green)
                            Text("Gemini is looking closely…", color = Ink, fontWeight = FontWeight.Bold)
                            Text("Identifying parts and writing your quiz", color = Muted, fontSize = 13.sp)
                        }
                    } else if (guide != null && !correcting) {
                        val result = guide!!
                        Text("GEMINI SUGGESTION", color = Green, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                        Text(
                            result.objectName,
                            color = Ink,
                            fontFamily = FontFamily.Serif,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            "${result.confidence}% identification confidence · ${result.category}",
                            color = Muted,
                            fontSize = 13.sp,
                        )
                        Text("Is this the object in your picture?", color = Ink, fontWeight = FontWeight.Bold)
                        Button(
                            onClick = { onGuideReady(result) },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                            shape = RoundedCornerShape(6.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DarkGreen),
                        ) {
                            Text("Yes, that’s correct", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                correction = ""
                                correcting = true
                            },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                            shape = RoundedCornerShape(6.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = DarkGreen),
                        ) {
                            Text("No, correct the object", fontWeight = FontWeight.Bold)
                        }
                    } else if (correcting) {
                        Text("What is the object?", color = Ink, fontFamily = FontFamily.Serif, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = correction,
                            onValueChange = { correction = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Object name") },
                            singleLine = true,
                        )
                        Button(
                            onClick = { analyze(bitmap, correction) },
                            enabled = correction.isNotBlank(),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DarkGreen),
                        ) {
                            Text("Generate corrected guide", fontWeight = FontWeight.Bold)
                        }
                    }
                    errorMessage?.let { message ->
                        Text(message, color = Red, fontSize = 14.sp)
                        if (!client.isConfigured) {
                            Text(
                                "Open local.properties and set GEMINI_API_KEY=your_key, then rebuild.",
                                color = Ink,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                    TextButton(
                        onClick = {
                            capturedBitmap = null
                            guide = null
                            errorMessage = null
                            correcting = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Retake photo", color = Green, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun AiFlowHeader(title: String, onBack: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextButton(onClick = onBack, modifier = Modifier.width(48.dp), contentPadding = PaddingValues(0.dp)) {
            Text("←", color = Ink, fontSize = 24.sp)
        }
        Text(
            title,
            modifier = Modifier.weight(1f),
            color = Ink,
            fontSize = 10.sp,
            letterSpacing = 1.4.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.width(48.dp))
    }
    HorizontalDivider(color = Line)
}

@Composable
private fun PermissionPanel(onRequest: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("Camera access", color = Ink, fontFamily = FontFamily.Serif, fontSize = 32.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Text(
            "Take a picture of an everyday object so Gemini can identify its parts.",
            color = Muted,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
        Button(onClick = onRequest, colors = ButtonDefaults.buttonColors(containerColor = DarkGreen)) {
            Text("Allow camera", fontWeight = FontWeight.Bold)
        }
    }
}

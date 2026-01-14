package com.rakshakavach.app

import android.Manifest
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rakshakavach.app.ui.theme.DangerRed
import com.rakshakavach.app.ui.theme.DangerRedDark
import com.rakshakavach.app.ui.theme.RakshaKavachTheme
import com.rakshakavach.app.ui.theme.SafeGreen
import com.rakshakavach.app.ui.theme.ShieldBlue
import com.rakshakavach.app.ui.theme.WarningOrange
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Add
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource

class MainActivity : ComponentActivity() {
    
    private var sharedImageUri: Uri? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        if (intent?.action == Intent.ACTION_SEND && intent.type?.startsWith("image/") == true) {
            sharedImageUri = intent.getParcelableExtra(Intent.EXTRA_STREAM)
        }
        
        setContent {
            RakshaKavachTheme(darkTheme = true) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    RakshaKavachApp(sharedImageUri) {
                        sharedImageUri = null
                    }
                }
            }
        }
    }
    
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.action == Intent.ACTION_SEND && intent.type?.startsWith("image/") == true) {
            sharedImageUri = intent.getParcelableExtra(Intent.EXTRA_STREAM)
            setContent {
                RakshaKavachTheme(darkTheme = true) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        RakshaKavachApp(sharedImageUri) {
                            sharedImageUri = null
                        }
                    }
                }
            }
        }
    }
}

private fun loadBitmapFromUri(uri: Uri, context: android.content.Context): Bitmap? {
    return try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                decoder.isMutableRequired = true
            }
        } else {
            @Suppress("DEPRECATION")
            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        }
    } catch (e: SecurityException) {
        null
    } catch (e: Exception) {
        null
    }
}

private fun scaleBitmapForAI(bitmap: Bitmap): Bitmap {
    val maxSize = 512
    val width = bitmap.width
    val height = bitmap.height
    val (newWidth, newHeight) = if (width > height) {
        maxSize to (maxSize.toFloat() / width * height).toInt()
    } else {
        (maxSize.toFloat() / height * width).toInt() to maxSize
    }

    return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RakshaKavachApp(sharedImageUri: Uri?, onImageProcessed: () -> Unit = {}) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    var languageRefresh by remember { mutableStateOf(0) }
    val strings = remember(languageRefresh) { AppStrings.get(context) }
    
    var selectedTab by remember { mutableIntStateOf(0) }
    var isMonitoring by remember { mutableStateOf(false) }
    var currentStatus by remember { mutableStateOf(strings.tapToStart) }
    var scamAlert by remember { mutableStateOf<ScamResult?>(null) }
    var showAlertDialog by remember { mutableStateOf(false) }
    var isAnalyzing by remember { mutableStateOf(false) }
    
    val audioRecorder = remember { AudioRecorder(context) }
    
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            isMonitoring = true
            currentStatus = "Listening..."
        } else {
            Toast.makeText(context, "Microphone permission required", Toast.LENGTH_LONG).show()
        }
    }
    
    val photoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isAnalyzing = true
                currentStatus = "Analyzing image..."
                
                val bitmap = loadBitmapFromUri(uri, context)
                if (bitmap != null) {
                    val optimizedBitmap = scaleBitmapForAI(bitmap)
                    val result = RakshaAI.analyzeImage(optimizedBitmap, AppStrings.isHindi(context))
                    scamAlert = result
                    showAlertDialog = true
                    
                    when {
                        result.isError -> {
                            currentStatus = "Analysis failed"
                        }
                        result.isScam -> {
                            ScamAlertUtils.triggerScamAlert(context, result.confidence, result.reason)
                            currentStatus = "⚠️ SCAM DETECTED!"
                        }
                        else -> {
                            ScamAlertUtils.triggerSafeVibration(context)
                            currentStatus = "✅ Looks safe"
                        }
                    }
                } else {
                    scamAlert = ScamResult.error("Failed to load image. Please try sharing from Gallery instead.")
                    showAlertDialog = true
                    currentStatus = "Failed to load image"
                }
                
                isAnalyzing = false
            }
        }
    }
    var lastProcessedUri by remember { mutableStateOf<Uri?>(null) }
    LaunchedEffect(sharedImageUri) {
        if (sharedImageUri != null && sharedImageUri != lastProcessedUri) {
            lastProcessedUri = sharedImageUri

            selectedTab = 1
            isAnalyzing = true
            currentStatus = "Analyzing screenshot..."
            
            val bitmap = loadBitmapFromUri(sharedImageUri!!, context)
            if (bitmap != null) {
                val optimizedBitmap = scaleBitmapForAI(bitmap)
                val result = RakshaAI.analyzeImage(optimizedBitmap, AppStrings.isHindi(context))
                scamAlert = result
                showAlertDialog = true
                
                when {
                    result.isError -> {
                        currentStatus = "Analysis failed"
                    }
                    result.isScam -> {
                        ScamAlertUtils.triggerScamAlert(context, result.confidence, result.reason)
                        currentStatus = "⚠️ SCAM DETECTED!"
                    }
                    else -> {
                        ScamAlertUtils.triggerSafeVibration(context)
                        currentStatus = "✅ Looks safe"
                    }
                }
            } else {
                scamAlert = ScamResult.error("Failed to load shared image. The file may be inaccessible.")
                showAlertDialog = true
                currentStatus = "Failed to load image"
            }
            
            isAnalyzing = false
            onImageProcessed()
            lastProcessedUri = null
        }
    }
    
    LaunchedEffect(isMonitoring) {
        if (isMonitoring) {
            audioRecorder.startRecording()
                .catch { e ->
                    currentStatus = "Error: ${e.message}"
                    isMonitoring = false
                }
                .collect { chunk ->
                    when (chunk) {
                        is AudioChunk.Started -> {
                            currentStatus = "Listening for scams..."
                        }
                        is AudioChunk.Data -> {
                            currentStatus = "Analyzing audio..."
                            val result = RakshaAI.analyzeAudio(chunk.bytes, AppStrings.isHindi(context))
                            
                            when {
                                result.isError -> {
                                    currentStatus = "Listening... (Analysis error)"
                                }
                                result.isScam -> {
                                    scamAlert = result
                                    showAlertDialog = true
                                    ScamAlertUtils.triggerScamAlert(context, result.confidence, result.reason)
                                    currentStatus = "⚠️ SCAM DETECTED!"
                                }
                                else -> {
                                    currentStatus = "Listening... (Safe)"
                                }
                            }
                        }
                        is AudioChunk.Silence -> {
                            currentStatus = "Listening... (Quiet)"
                        }
                        is AudioChunk.Error -> {
                            currentStatus = "Error: ${chunk.message}"
                            isMonitoring = false
                        }
                    }
                }
        }
    }
    
    DisposableEffect(Unit) {
        onDispose {
            audioRecorder.stopRecording()
        }
    }
    
    val pagerState = rememberPagerState(pageCount = { 3 })
    
    LaunchedEffect(selectedTab) {
        pagerState.animateScrollToPage(selectedTab)
    }
    
    LaunchedEffect(pagerState.currentPage) {
        selectedTab = pagerState.currentPage
    }
    
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
        ) {
            HeaderSection(strings = strings)
            
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text(strings.voiceMonitor) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text(strings.screenshot) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text(strings.settings) }
                )
            }
            
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) { page ->
                when (page) {
                    0 -> VoiceMonitorScreen(
                        isMonitoring = isMonitoring,
                        currentStatus = currentStatus,
                        strings = strings,
                        onStartStop = {
                            if (isMonitoring) {
                                isMonitoring = false
                                audioRecorder.stopRecording()
                                currentStatus = strings.protectionStopped
                            } else {
                                if (audioRecorder.hasPermission()) {
                                    isMonitoring = true
                                    currentStatus = strings.starting
                                } else {
                                    permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        }
                    )
                    1 -> ScreenshotScreen(
                        isAnalyzing = isAnalyzing,
                        strings = strings,
                        onPickImage = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    )
                    2 -> SettingsScreen(
                        onLanguageChanged = { languageRefresh++ }
                    )
                }
            }
        }
        
        ScamAlertOverlay(isActive = scamAlert?.isScam == true && showAlertDialog)
        
        if (showAlertDialog && scamAlert != null) {
            ScamResultDialog(
                result = scamAlert!!,
                onDismiss = {
                    showAlertDialog = false
                    scamAlert = null
                }
            )
        }
    }
}

@Composable
fun HeaderSection(strings: AppStrings.Strings) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_raksha_logo),
                contentDescription = "RakshaKavach Logo",
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = strings.appName,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = strings.appTagline,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun VoiceMonitorScreen(
    isMonitoring: Boolean,
    currentStatus: String,
    strings: AppStrings.Strings,
    onStartStop: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Big Monitoring Button
        Box(
            modifier = Modifier
                .size(200.dp)
                .scale(if (isMonitoring) scale else 1f)
                .clip(CircleShape)
                .background(
                    if (isMonitoring) {
                        Brush.radialGradient(
                            colors = listOf(SafeGreen, SafeGreen.copy(alpha = 0.7f))
                        )
                    } else {
                        Brush.radialGradient(
                            colors = listOf(ShieldBlue, ShieldBlue.copy(alpha = 0.7f))
                        )
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            IconButton(
                onClick = onStartStop,
                modifier = Modifier.fillMaxSize()
            ) {
                Icon(
                    imageVector = Icons.Default.Mic,
                    contentDescription = if (isMonitoring) "Stop" else "Start",
                    tint = Color.White,
                    modifier = Modifier.size(80.dp)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Status Text
        Text(
            text = if (isMonitoring) strings.protectionActive else strings.tapToStart,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = if (isMonitoring) SafeGreen else MaterialTheme.colorScheme.onBackground
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = currentStatus,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Instructions Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = strings.speakerphoneMode,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = strings.speakerphoneInstructions,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun ScreenshotScreen(
    isAnalyzing: Boolean,
    strings: AppStrings.Strings,
    onPickImage: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        AnimatedVisibility(
            visible = isAnalyzing,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(60.dp),
                    color = ShieldBlue
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = strings.analyzingScreenshot,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
        
        AnimatedVisibility(
            visible = !isAnalyzing,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Image,
                    contentDescription = "Screenshot",
                    tint = ShieldBlue,
                    modifier = Modifier.size(80.dp)
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Text(
                    text = strings.screenshotScanner,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Button(
                    onClick = onPickImage,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ShieldBlue
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoLibrary,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = strings.pickFromGallery,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = strings.orShareFromApp,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = strings.shareInstructions,
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Start,
                            lineHeight = 24.sp
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Text(
                    text = strings.detects,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun ScamResultDialog(
    result: ScamResult,
    onDismiss: () -> Unit
) {
    val containerColor = when {
        result.isError -> WarningOrange
        result.isScam -> DangerRedDark
        else -> SafeGreen
    }
    
    val icon = when {
        result.isError -> Icons.Default.Error
        result.isScam -> Icons.Default.Warning
        else -> Icons.Default.CheckCircle
    }
    
    val title = when {
        result.isError -> "⚠️ ANALYSIS FAILED"
        result.isScam -> "🚨 SCAM DETECTED!"
        else -> "✅ LOOKS SAFE"
    }
    
    val buttonText = when {
        result.isError -> "Try Again"
        result.isScam -> "I Understand"
        else -> "Great!"
    }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = containerColor,
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(48.dp)
            )
        },
        title = {
            Text(
                text = title,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column {
                Text(
                    text = result.reason,
                    color = Color.White.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center
                )
                if (!result.isError) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Confidence: ${(result.confidence * 100).toInt()}%",
                        color = Color.White.copy(alpha = 0.7f),
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = containerColor
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = buttonText,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = if (result.isScam) {
            {
                IconButton(onClick = onDismiss) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color.White
                    )
                }
            }
        } else null
    )
}

@Composable
fun SettingsScreen(
    onLanguageChanged: () -> Unit = {}
) {
    val context = LocalContext.current
    var settings by remember { mutableStateOf(GuardianManager.loadSettings(context)) }
    var hasSmsPermission by remember { mutableStateOf(GuardianManager.hasSmsPermission(context)) }
    var isHindi by remember { mutableStateOf(AppStrings.isHindi(context)) }
    val strings = remember(isHindi) { AppStrings.get(context) }
    
    val smsPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasSmsPermission = isGranted
        if (isGranted) {
            Toast.makeText(context, strings.smsPermissionGranted, Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, strings.smsPermissionRequired, Toast.LENGTH_LONG).show()
        }
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = ShieldBlue.copy(alpha = 0.15f)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.language,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.english,
                        color = if (!isHindi) ShieldBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (!isHindi) FontWeight.Bold else FontWeight.Normal
                    )
                    Switch(
                        checked = isHindi,
                        onCheckedChange = { hindi ->
                            isHindi = hindi
                            AppStrings.setLanguage(
                                context, 
                                if (hindi) AppStrings.Language.HINDI else AppStrings.Language.ENGLISH
                            )
                            onLanguageChanged()
                        },
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                    Text(
                        text = strings.hindi,
                        color = if (isHindi) ShieldBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (isHindi) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = "Settings",
                tint = ShieldBlue,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = strings.trustedGuardian,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = strings.guardianDescription,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (settings.isEnabled) SafeGreen.copy(alpha = 0.2f) 
                                 else MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = strings.enableGuardianAlerts,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (settings.isEnabled) strings.sosAlertsActive else strings.turnOnToEnable,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = settings.isEnabled,
                    onCheckedChange = { enabled ->
                        settings = settings.copy(isEnabled = enabled)
                        GuardianManager.saveSettings(context, settings)
                    }
                )
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        OutlinedTextField(
            value = settings.userName,
            onValueChange = { name ->
                settings = settings.copy(userName = name)
                GuardianManager.saveSettings(context, settings)
            },
            label = { Text(strings.yourName) },
            placeholder = { Text(strings.yourNamePlaceholder) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = strings.yourNameHint,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = "${strings.guardian} (${settings.guardians.size}/${GuardianManager.MAX_GUARDIANS})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        settings.guardians.forEachIndexed { index, guardian ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${strings.guardian} ${index + 1}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = ShieldBlue
                        )
                        if (settings.guardians.size > 1) {
                            IconButton(
                                onClick = {
                                    val newList = settings.guardians.toMutableList()
                                    newList.removeAt(index)
                                    settings = settings.copy(guardians = newList)
                                    GuardianManager.saveSettings(context, settings)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = strings.deleteGuardian,
                                    tint = DangerRed
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    OutlinedTextField(
                        value = guardian.name,
                        onValueChange = { name ->
                            val newList = settings.guardians.toMutableList()
                            newList[index] = guardian.copy(name = name)
                            settings = settings.copy(guardians = newList)
                            GuardianManager.saveSettings(context, settings)
                        },
                        label = { Text(strings.guardianName) },
                        placeholder = { Text(strings.guardianNamePlaceholder) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    OutlinedTextField(
                        value = guardian.phone,
                        onValueChange = { phone ->
                            val newList = settings.guardians.toMutableList()
                            newList[index] = guardian.copy(phone = phone.filter { it.isDigit() })
                            settings = settings.copy(guardians = newList)
                            GuardianManager.saveSettings(context, settings)
                        },
                        label = { Text(strings.guardianPhone) },
                        placeholder = { Text(strings.guardianPhonePlaceholder) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        if (settings.guardians.size < GuardianManager.MAX_GUARDIANS) {
            Button(
                onClick = {
                    val newList = settings.guardians.toMutableList()
                    newList.add(GuardianManager.Guardian())
                    settings = settings.copy(guardians = newList)
                    GuardianManager.saveSettings(context, settings)
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = ShieldBlue)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.addGuardian, fontWeight = FontWeight.Bold)
            }
        } else {
            Text(
                text = strings.maxGuardiansReached,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        if (!hasSmsPermission) {
            Button(
                onClick = {
                    smsPermissionLauncher.launch(Manifest.permission.SEND_SMS)
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = WarningOrange)
            ) {
                Text(strings.grantSmsPermission, fontWeight = FontWeight.Bold)
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = strings.smsPermissionRequired,
                style = MaterialTheme.typography.bodySmall,
                color = WarningOrange
            )
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SafeGreen.copy(alpha = 0.2f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Granted",
                        tint = SafeGreen
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = strings.smsPermissionGranted,
                        color = SafeGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        if (settings.isValid() && hasSmsPermission) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = ShieldBlue.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = strings.guardianAlertsReady,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ShieldBlue
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = strings.guardianAlertsReadyDesc,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = strings.howItWorks,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = strings.howItWorksDesc,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

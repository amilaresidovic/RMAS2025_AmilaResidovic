package com.example.zavrsniprojekat.screens

import android.Manifest
import android.content.Context
import android.graphics.*
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.exifinterface.media.ExifInterface
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import com.example.zavrsniprojekat.navigation.Screen
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.io.File
import java.io.FileOutputStream
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.Executor

@Composable
fun CameraScreen(navController: NavController){

    val context = LocalContext.current

    var hasCameraPermission by remember{
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                    == android.content.pm.PackageManager.PERMISSION_GRANTED
        )
    }

    var isProcessing by remember {mutableStateOf(false)}

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = {granted ->
            hasCameraPermission = granted
            if (!granted) {
                Toast.makeText(context, "Potrebna je dozvola za kameru", Toast.LENGTH_LONG).show()
                navController.popBackStack()
            }
        }
    )

    LaunchedEffect(Unit){
        if (!hasCameraPermission){
            launcher.launch(Manifest.permission.CAMERA)
        }
    }

    if (hasCameraPermission){
        CameraPreviewScreen(
            navController = navController,
            isProcessing = isProcessing,
            setProcessing = {isProcessing = it}
        )
    } else{
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Color.White)
        }
    }
}

@Composable
private fun CameraPreviewScreen(
    navController: NavController,
    isProcessing: Boolean,
    setProcessing: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember {ProcessCameraProvider.getInstance(context)}
    var imageCapture: ImageCapture? by remember {mutableStateOf(null)}

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            factory = {ctx ->
                val previewView = PreviewView(ctx)
                val executor = ContextCompat.getMainExecutor(ctx)

                cameraProviderFuture.addListener({
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }

                    @Suppress("DEPRECATION")
                    imageCapture = ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
                        .setTargetResolution(android.util.Size(1920, 1080))
                        .build()

                    val cameraSelector = CameraSelector.Builder()
                        .requireLensFacing(CameraSelector.LENS_FACING_BACK)
                        .build()

                    try{
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            cameraSelector,
                            preview,
                            imageCapture
                        )
                    } catch (e: Exception){
                        e.printStackTrace()
                    }
                }, executor)

                previewView
            },
            modifier = Modifier.fillMaxSize()
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasWidth = size.width
            val canvasHeight = size.height

            val rectWidth = canvasWidth * 0.8f
            val rectHeight = canvasHeight * 0.3f
            val left = (canvasWidth - rectWidth) / 2
            val top = (canvasHeight - rectHeight) / 2

            drawRect(
                color = Color.White,
                topLeft = androidx.compose.ui.geometry.Offset(left, top),
                size = androidx.compose.ui.geometry.Size(rectWidth, rectHeight),
                style = Stroke(
                    width = 4f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 20f), 0f)
                )
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter),
            color = Color.Black.copy(alpha = 0.5f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {navController.popBackStack()}) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Nazad",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        "Skeniraj kalorimetar",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        "Poravnaj brojeve u okvir",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(Color.Black.copy(alpha = 0.5f))
                .padding(vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isProcessing){
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.size(70.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "Obrađujem sliku...",
                    color = Color.White,
                    fontSize = 16.sp
                )
            } else {
                FloatingActionButton(
                    onClick = {
                        imageCapture?.let {capture ->
                            takePhoto(
                                imageCapture = capture,
                                executor = ContextCompat.getMainExecutor(context),
                                context = context,
                                navController = navController,
                                setProcessing = setProcessing
                            )
                        }
                    },
                    containerColor = Color.White,
                    modifier = Modifier.size(70.dp),
                    shape = CircleShape
                ) {
                    Icon(
                        Icons.Filled.Add,
                        contentDescription = "Slikaj",
                        tint = Color(0xFF678AB6),
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }
    }
}

private fun takePhoto(
    imageCapture: ImageCapture,
    executor: Executor,
    context: Context,
    navController: NavController,
    setProcessing: (Boolean) -> Unit
) {
    setProcessing(true)

    val photoFile = File(
        context.cacheDir,
        SimpleDateFormat("yyyy-MM-dd-HH-mm-ss-SSS", Locale.US)
            .format(System.currentTimeMillis()) + ".jpg"
    )

    val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

    imageCapture.takePicture(
        outputOptions, executor,
        object : ImageCapture.OnImageSavedCallback{
            override fun onImageSaved(output: ImageCapture.OutputFileResults){
                try{
                    var bitmap = BitmapFactory.decodeFile(photoFile.absolutePath)
                    bitmap = correctImageOrientation(photoFile.absolutePath, bitmap)
                    val processedBitmap = preprocessImageForOCR(bitmap)

                    val outputStream = FileOutputStream(photoFile)
                    processedBitmap.compress(Bitmap.CompressFormat.JPEG, 95, outputStream)
                    outputStream.flush()
                    outputStream.close()

                    processImageWithMLKit(context, photoFile.absolutePath) {extractedText ->
                        setProcessing(false)

                        val encodedPath = URLEncoder.encode(photoFile.absolutePath, StandardCharsets.UTF_8.toString())
                        val encodedText = URLEncoder.encode(extractedText, StandardCharsets.UTF_8.toString())

                        navController.navigate("${Screen.NewReading.route}/$encodedPath/$encodedText") {
                            popUpTo(Screen.Home.route)
                        }
                    }
                }catch (e: Exception) {
                    setProcessing(false)
                    Toast.makeText(context, "Greška pri obradi slike", Toast.LENGTH_SHORT).show()
                    e.printStackTrace()
                }
            }

            override fun onError(exception: ImageCaptureException) {
                setProcessing(false)
                Toast.makeText(context, "Greška pri snimanju slike", Toast.LENGTH_SHORT).show()
            }
        }
    )
}

private fun correctImageOrientation(imagePath: String, bitmap: Bitmap): Bitmap{
    val exif = ExifInterface(imagePath)
    val orientation = exif.getAttributeInt(
        ExifInterface.TAG_ORIENTATION,
        ExifInterface.ORIENTATION_NORMAL
    )

    return when (orientation){
        ExifInterface.ORIENTATION_ROTATE_90 -> rotateBitmap(bitmap, 90f)
        ExifInterface.ORIENTATION_ROTATE_180 -> rotateBitmap(bitmap, 180f)
        ExifInterface.ORIENTATION_ROTATE_270 -> rotateBitmap(bitmap, 270f)
        ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> flipBitmap(bitmap, horizontal = true)
        ExifInterface.ORIENTATION_FLIP_VERTICAL -> flipBitmap(bitmap, horizontal = false)
        else -> bitmap
    }
}

@Suppress("UseKtxCreateBitmap")
private fun rotateBitmap(bitmap: Bitmap, degrees: Float): Bitmap{
    val matrix = Matrix()
    matrix.postRotate(degrees)
    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
}

@Suppress("UseKtxCreateBitmap")
private fun flipBitmap(bitmap: Bitmap, horizontal: Boolean): Bitmap {
    val matrix = Matrix()
    if (horizontal) {
        matrix.preScale(-1f, 1f)
    } else{
        matrix.preScale(1f, -1f)
    }
    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
}

private fun preprocessImageForOCR(
    bitmap: Bitmap,
    contrast: Float = 1.5f,
    brightness: Float = 20f
): Bitmap{
    val grayscale = toGrayscale(bitmap)
    val contrasted = adjustContrast(grayscale, contrast)
    val brightened = adjustBrightness(contrasted, brightness)
    return brightened
}

@Suppress("UseKtxCreateBitmap")
private fun toGrayscale(bitmap: Bitmap): Bitmap {
    val width = bitmap.width
    val height = bitmap.height
    val grayscaleBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)

    val canvas = Canvas(grayscaleBitmap)
    val paint = Paint()
    val colorMatrix = ColorMatrix()
    colorMatrix.setSaturation(0f)
    val colorFilter = ColorMatrixColorFilter(colorMatrix)
    paint.colorFilter = colorFilter
    canvas.drawBitmap(bitmap, 0f, 0f, paint)

    return grayscaleBitmap
}

@Suppress("UseKtxCreateBitmap")
private fun adjustContrast(bitmap: Bitmap, contrast: Float): Bitmap{
    val width = bitmap.width
    val height = bitmap.height
    val newBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)

    val canvas = Canvas(newBitmap)
    val paint = Paint()

    val scale = contrast
    val translate = (-.5f * scale + .5f) * 255f

    val colorMatrix = ColorMatrix(floatArrayOf(
        scale, 0f, 0f, 0f, translate,
        0f, scale, 0f, 0f, translate,
        0f, 0f, scale, 0f, translate,
        0f, 0f, 0f, 1f, 0f
    ))

    paint.colorFilter = ColorMatrixColorFilter(colorMatrix)
    canvas.drawBitmap(bitmap, 0f, 0f, paint)

    return newBitmap
}

@Suppress("UseKtxCreateBitmap")
private fun adjustBrightness(bitmap: Bitmap, brightness: Float): Bitmap {
    val width = bitmap.width
    val height = bitmap.height
    val newBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)

    val canvas = Canvas(newBitmap)
    val paint = Paint()

    val colorMatrix = ColorMatrix(floatArrayOf(
        1f, 0f, 0f, 0f, brightness,
        0f, 1f, 0f, 0f, brightness,
        0f, 0f, 1f, 0f, brightness,
        0f, 0f, 0f, 1f, 0f
    ))

    paint.colorFilter = ColorMatrixColorFilter(colorMatrix)
    canvas.drawBitmap(bitmap, 0f, 0f, paint)

    return newBitmap
}

private fun processImageWithMLKit(
    context: Context,
    imagePath: String,
    onTextExtracted: (String) -> Unit
) {
    try {
        val bitmap = BitmapFactory.decodeFile(imagePath)
        val image = InputImage.fromBitmap(bitmap, 0)
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

        recognizer.process(image)
            .addOnSuccessListener {visionText ->
                val allText = StringBuilder()

                for (block in visionText.textBlocks) {
                    for (line in block.lines) {
                        allText.append(line.text).append(" ")
                    }
                }

                val extractedText = allText.toString()
                android.util.Log.d("OCR_DEBUG", "Izvučen tekst: $extractedText")

                val numberPattern = Regex("""(\d+[.,]?\d*)""")
                val matches = numberPattern.findAll(extractedText)
                val numbers = matches.map {
                    it.value.replace(",", ".")
                }.filter {
                    it.replace(".", "").length >= 2
                }.toList()

                android.util.Log.d("OCR_DEBUG", "Pronađeni brojevi: $numbers")

                if (numbers.isNotEmpty()) {
                    val bestNumber = numbers.maxByOrNull {
                        it.replace(".", "").length
                    } ?: numbers.first()

                    android.util.Log.d("OCR_DEBUG", "Odabran broj: $bestNumber")

                    onTextExtracted(bestNumber)
                } else {
                    Toast.makeText(
                        context,
                        "Nisam pronašao brojeve. Pokušaj ponovo ili unesi ručno.",
                        Toast.LENGTH_LONG
                    ).show()
                    onTextExtracted("")
                }
            }
            .addOnFailureListener {e ->
                android.util.Log.e("OCR_DEBUG", "Greška: ${e.message}")
                Toast.makeText(
                    context,
                    "Greška pri čitanju teksta",
                    Toast.LENGTH_SHORT
                ).show()
                onTextExtracted("")
            }
    } catch (e: Exception) {
        android.util.Log.e("OCR_DEBUG", "Exception: ${e.message}")
        Toast.makeText(
            context,
            "Greška pri obradi slike",
            Toast.LENGTH_SHORT
        ).show()
        onTextExtracted("")
    }
}
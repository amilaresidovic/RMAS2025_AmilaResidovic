package com.example.zavrsniprojekat

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.graphics.*
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import androidx.compose.material.icons.filled.Add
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
import com.example.zavrsniprojekat.ui.theme.ZavrsniProjekatTheme
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.Executor

class CameraActivity : ComponentActivity() {

    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            Toast.makeText(this, "Potrebna je dozvola za kameru", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }

        setContent {
            ZavrsniProjekatTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    CameraScreen()
                }
            }
        }
    }

    @Composable
    private fun CameraScreen() {
        var isProcessing by remember { mutableStateOf(false) }
        val context = LocalContext.current
        val lifecycleOwner = LocalLifecycleOwner.current
        val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
        var imageCapture: ImageCapture? by remember { mutableStateOf(null) }

        Box(modifier = Modifier.fillMaxSize()) {
            AndroidView(
                factory = { ctx ->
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

                        try {
                            cameraProvider.unbindAll()
                            cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                cameraSelector,
                                preview,
                                imageCapture
                            )
                        } catch (e: Exception) {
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
                    color = androidx.compose.ui.graphics.Color.White,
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
                color = androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.5f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { finish() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Nazad",
                            tint = androidx.compose.ui.graphics.Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            "Skeniraj kalorimetar",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = androidx.compose.ui.graphics.Color.White
                        )
                        Text(
                            "Poravnaj brojeve u okvir",
                            fontSize = 14.sp,
                            color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.5f))
                    .padding(vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (isProcessing) {
                    CircularProgressIndicator(
                        color = androidx.compose.ui.graphics.Color.White,
                        modifier = Modifier.size(70.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Obrađujem sliku...",
                        color = androidx.compose.ui.graphics.Color.White,
                        fontSize = 16.sp
                    )
                } else {
                    FloatingActionButton(
                        onClick = {
                            imageCapture?.let { capture ->
                                takePhoto(
                                    imageCapture = capture,
                                    executor = ContextCompat.getMainExecutor(context),
                                    onProcessingChange = { isProcessing = it }
                                )
                            }
                        },
                        containerColor = androidx.compose.ui.graphics.Color.White,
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
        onProcessingChange: (Boolean) -> Unit
    ) {
        onProcessingChange(true)

        val photoFile = File(
            cacheDir,
            SimpleDateFormat("yyyy-MM-dd-HH-mm-ss-SSS", Locale.US)
                .format(System.currentTimeMillis()) + ".jpg"
        )

        val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

        imageCapture.takePicture(
            outputOptions, executor,
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    try {
                        var bitmap = BitmapFactory.decodeFile(photoFile.absolutePath)
                        bitmap = correctImageOrientation(photoFile.absolutePath, bitmap)
                        val processedBitmap = preprocessImageForOCR(bitmap)

                        val outputStream = FileOutputStream(photoFile)
                        processedBitmap.compress(Bitmap.CompressFormat.JPEG, 95, outputStream)
                        outputStream.flush()
                        outputStream.close()

                        processImageWithMLKit(photoFile.absolutePath) { extractedText ->
                            onProcessingChange(false)

                            val resultIntent = Intent().apply {
                                putExtra("imagePath", photoFile.absolutePath)
                                putExtra("extractedText", extractedText)
                            }
                            setResult(Activity.RESULT_OK, resultIntent)
                            finish()
                        }
                    } catch (e: Exception) {
                        onProcessingChange(false)
                        Toast.makeText(this@CameraActivity, "Greška pri obradi slike", Toast.LENGTH_SHORT).show()
                        e.printStackTrace()
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    onProcessingChange(false)
                    Toast.makeText(this@CameraActivity, "Greška pri snimanju slike", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    private fun correctImageOrientation(imagePath: String, bitmap: Bitmap): Bitmap {
        val exif = ExifInterface(imagePath)
        val orientation = exif.getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL
        )

        return when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> rotateBitmap(bitmap, 90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> rotateBitmap(bitmap, 180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> rotateBitmap(bitmap, 270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> flipBitmap(bitmap, horizontal = true)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> flipBitmap(bitmap, horizontal = false)
            else -> bitmap
        }
    }

    @Suppress("UseKtxCreateBitmap")
    private fun rotateBitmap(bitmap: Bitmap, degrees: Float): Bitmap {
        val matrix = Matrix()
        matrix.postRotate(degrees)
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    @Suppress("UseKtxCreateBitmap")
    private fun flipBitmap(bitmap: Bitmap, horizontal: Boolean): Bitmap {
        val matrix = Matrix()
        if (horizontal) {
            matrix.preScale(-1f, 1f)
        } else {
            matrix.preScale(1f, -1f)
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    private fun preprocessImageForOCR(
        bitmap: Bitmap,
        contrast: Float = 1.5f,
        brightness: Float = 20f
    ): Bitmap {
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
    private fun adjustContrast(bitmap: Bitmap, contrast: Float): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        val newBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)

        val canvas = Canvas(newBitmap)
        val paint = Paint()

        val scale = contrast
        val translate = (-.5f * scale + .5f) * 255f

        val colorMatrix = ColorMatrix(
            floatArrayOf(
                scale, 0f, 0f, 0f, translate,
                0f, scale, 0f, 0f, translate,
                0f, 0f, scale, 0f, translate,
                0f, 0f, 0f, 1f, 0f
            )
        )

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

        val colorMatrix = ColorMatrix(
            floatArrayOf(
                1f, 0f, 0f, 0f, brightness,
                0f, 1f, 0f, 0f, brightness,
                0f, 0f, 1f, 0f, brightness,
                0f, 0f, 0f, 1f, 0f
            )
        )

        paint.colorFilter = ColorMatrixColorFilter(colorMatrix)
        canvas.drawBitmap(bitmap, 0f, 0f, paint)

        return newBitmap
    }

    private fun processImageWithMLKit(
        imagePath: String,
        onTextExtracted: (String) -> Unit
    ) {
        try {
            val bitmap = BitmapFactory.decodeFile(imagePath)
            val image = InputImage.fromBitmap(bitmap, 0)
            val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

            recognizer.process(image)
                .addOnSuccessListener { visionText ->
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
                            this,
                            "Nisam pronašao brojeve. Pokušaj ponovo ili unesi ručno.",
                            Toast.LENGTH_LONG
                        ).show()
                        onTextExtracted("")
                    }
                }
                .addOnFailureListener { e ->
                    android.util.Log.e("OCR_DEBUG", "Greška: ${e.message}")
                    Toast.makeText(
                        this,
                        "Greška pri čitanju teksta",
                        Toast.LENGTH_SHORT
                    ).show()
                    onTextExtracted("")
                }
        } catch (e: Exception) {
            android.util.Log.e("OCR_DEBUG", "Exception: ${e.message}")
            Toast.makeText(
                this,
                "Greška pri obradi slike",
                Toast.LENGTH_SHORT
            ).show()
            onTextExtracted("")
        }
    }

    companion object {
        const val REQUEST_CODE = 1001
    }
}
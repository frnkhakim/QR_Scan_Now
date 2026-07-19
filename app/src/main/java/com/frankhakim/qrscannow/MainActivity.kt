package com.frankhakim.qrscannow

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import androidmads.library.qrgenearator.QRGContents
import androidmads.library.qrgenearator.QRGEncoder
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.textfield.TextInputEditText
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var btnScan: MaterialButton
    private lateinit var txtResult: TextView
    private lateinit var imgQR: ImageView
    private lateinit var cardQR: MaterialCardView
    private lateinit var btnShareQR: MaterialButton
    private var generatedBitmap: Bitmap? = null

    private val scanLauncher = registerForActivityResult(ScanContract()) { result ->
        if (result.contents == null) {
            txtResult.text = getString(R.string.cancelled)
        } else {
            val scanned = result.contents
            txtResult.text = scanned
            lifecycleScope.launch {
                DatabaseProvider
                    .getDatabase(this@MainActivity)
                    .scanDao()
                    .insert(ScanEntity(text = scanned, timestamp = System.currentTimeMillis()))
            }
            txtResult.setOnLongClickListener {
                copyResult(scanned)
                true
            }
            if (scanned.startsWith("http")) {
                androidx.appcompat.app.AlertDialog.Builder(this@MainActivity)
                    .setTitle("Open Link")
                    .setMessage(scanned)
                    .setPositiveButton("Open") { _, _ ->
                        startActivity(Intent(Intent.ACTION_VIEW, scanned.toUri()))
                    }
                    .setNegativeButton("Dismiss", null)
                    .show()
            }
        }
    }

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) launchScan()
        else txtResult.text = getString(R.string.camera_permission_denied)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("settings", MODE_PRIVATE)
        val isDark = prefs.getBoolean("dark_mode", false)
        AppCompatDelegate.setDefaultNightMode(
            if (isDark) AppCompatDelegate.MODE_NIGHT_YES
            else AppCompatDelegate.MODE_NIGHT_NO
        )

        setContentView(R.layout.activity_main)

        btnScan = findViewById(R.id.btnScan)
        txtResult = findViewById(R.id.txtResult)
        imgQR = findViewById(R.id.imgQR)
        cardQR = findViewById(R.id.cardQR)
        btnShareQR = findViewById(R.id.btnShareQR)

        // Scan
        btnScan.setOnClickListener {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED
            ) launchScan()
            else requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }

        // History
        findViewById<MaterialButton>(R.id.btnHistory).setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }

        // QR Generator
        val edtGenerate = findViewById<TextInputEditText>(R.id.edtGenerate)
        val btnGenerate = findViewById<MaterialButton>(R.id.btnGenerate)

        btnGenerate.setOnClickListener {
            val text = edtGenerate.text.toString().trim()
            if (text.isNotEmpty()) {
                val encoder = QRGEncoder(text, null, QRGContents.Type.TEXT, 800)
                val bitmap: Bitmap = encoder.bitmap
                generatedBitmap = bitmap
                imgQR.setImageBitmap(bitmap)
                cardQR.visibility = View.VISIBLE
                btnShareQR.visibility = View.VISIBLE
            }
        }

        // Share / Save QR
        btnShareQR.setOnClickListener {
            shareQRImage()
        }

        // Dark mode toggle (SwitchMaterial)
        val switchDarkMode = findViewById<SwitchMaterial>(R.id.btnToggleDarkMode)
        switchDarkMode.isChecked = isDark
        switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("dark_mode", isChecked).apply()
            AppCompatDelegate.setDefaultNightMode(
                if (isChecked) AppCompatDelegate.MODE_NIGHT_YES
                else AppCompatDelegate.MODE_NIGHT_NO
            )
        }
    }

    private fun launchScan() {
        scanLauncher.launch(
            ScanOptions().apply {
                setDesiredBarcodeFormats(ScanOptions.ALL_CODE_TYPES)
                setPrompt(getString(R.string.scan_prompt))
                setBeepEnabled(true)
                setOrientationLocked(false)
            }
        )
    }

    private fun copyResult(text: String) {
        val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(getString(R.string.qr_result), text))
        Toast.makeText(this, getString(R.string.copied_to_clipboard), Toast.LENGTH_SHORT).show()
    }

    private fun saveBitmap(bitmap: Bitmap) {
        val filename = "QR_${System.currentTimeMillis()}.png"
        val uri = contentResolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            }
        )
        uri?.let {
            contentResolver.openOutputStream(it)?.use { output ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)
            }
        }
    }

    private fun shareQRImage() {
        generatedBitmap ?: return
        saveBitmap(generatedBitmap!!)
        Toast.makeText(this, getString(R.string.qr_saved), Toast.LENGTH_SHORT).show()
    }
}

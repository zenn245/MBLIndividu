package com.example.zain_uchrowi

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.zain_uchrowi.databinding.ActivityQrCodeBinding
import com.google.zxing.BarcodeFormat
import com.journeyapps.barcodescanner.BarcodeEncoder

/**
 * Activity for generating QR codes from custom text, product codes, or Si Maju promo presets.
 */
class QrCodeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityQrCodeBinding
    private var generatedBitmap: Bitmap? = null
    private var encodedText: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityQrCodeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupListeners()
        handleInitialExtra()
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.etQrInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                binding.btnClearInput.visibility = if (s.isNullOrEmpty()) View.GONE else View.VISIBLE
            }
        })

        binding.btnClearInput.setOnClickListener {
            resetQrDisplay()
        }

        binding.btnGenerateQr.setOnClickListener {
            val inputText = binding.etQrInput.text?.toString()?.trim().orEmpty()
            generateQrCode(inputText)
        }

        val presets = mapOf(
            binding.chipBonejoint to "SIMAJU-PROD-BONEJOINT-B12",
            binding.chipTurmeric to "SIMAJU-PROD-TURMERIC-DAILY",
            binding.chipPromo to "SIMAJU-PROMO-WELLNESS25"
        )
        presets.forEach { (chip, code) ->
            chip.setOnClickListener {
                binding.etQrInput.setText(code)
                binding.etQrInput.setSelection(code.length)
                generateQrCode(code)
            }
        }

        binding.btnCopyQrText.setOnClickListener {
            val textToCopy = encodedText ?: return@setOnClickListener
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("QR Code Text", textToCopy))
            Toast.makeText(this, "Teks QR disalin ke clipboard", Toast.LENGTH_SHORT).show()
        }

        binding.btnSaveQr.setOnClickListener {
            saveQrBitmapToGallery()
        }
    }

    private fun handleInitialExtra() {
        val initialText = intent.getStringExtra(EXTRA_QR_TEXT)?.trim().orEmpty()
        if (initialText.isNotEmpty()) {
            binding.etQrInput.setText(initialText)
            binding.etQrInput.setSelection(initialText.length)
            generateQrCode(initialText)
        }
    }

    private fun generateQrCode(inputText: String) {
        if (inputText.isEmpty()) {
            Toast.makeText(this, "Masukkan teks terlebih dahulu!", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val barcodeEncoder = BarcodeEncoder()
            val bitmap = barcodeEncoder.encodeBitmap(
                inputText,
                BarcodeFormat.QR_CODE,
                512,
                512
            )
            generatedBitmap = bitmap
            encodedText = inputText

            binding.ivQrResult.setImageBitmap(bitmap)
            binding.layoutQrPlaceholder.visibility = View.GONE
            binding.layoutQrActions.visibility = View.VISIBLE
            binding.tvQrStatus.text = "QR Code aktif untuk:\n\"$inputText\""
        } catch (e: Exception) {
            Toast.makeText(this, "Gagal membuat QR Code: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun resetQrDisplay() {
        binding.etQrInput.text?.clear()
        binding.ivQrResult.setImageDrawable(null)
        binding.layoutQrPlaceholder.visibility = View.VISIBLE
        binding.layoutQrActions.visibility = View.GONE
        binding.tvQrStatus.text = "Masukkan teks lalu tekan Generate QR Code"
        generatedBitmap = null
        encodedText = null
    }

    private fun saveQrBitmapToGallery() {
        val bitmap = generatedBitmap ?: return
        val fileName = "SiMaju_QR_${System.currentTimeMillis()}.png"
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/SiMaju")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }

        val uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
        if (uri == null) {
            Toast.makeText(this, "Gagal menyimpan gambar QR Code", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            contentResolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            contentResolver.update(uri, values, null, null)
            Toast.makeText(this, "QR Code disimpan ke Pictures/SiMaju", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            contentResolver.delete(uri, null, null)
            Toast.makeText(this, "Gagal menyimpan: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        const val EXTRA_QR_TEXT = "extra_qr_text"
    }
}

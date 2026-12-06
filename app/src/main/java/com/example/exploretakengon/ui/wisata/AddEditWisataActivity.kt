package com.example.exploretakengon.ui.wisata

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.exploretakengon.R
import com.example.exploretakengon.data.db.DatabaseHelper
import com.example.exploretakengon.data.model.Wisata
import com.example.exploretakengon.databinding.ActivityAddEditWisataBinding
import java.io.File
import java.io.FileOutputStream

class AddEditWisataActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_WISATA = "extra_wisata"
    }

    private lateinit var binding: ActivityAddEditWisataBinding
    private lateinit var dbHelper: DatabaseHelper
    private var editingWisata: Wisata? = null

    private val categories = listOf(
        "Danau & Air",
        "Pegunungan",
        "Sejarah & Budaya",
        "Agrowisata",
        "Kuliner & Cafe"
    )

    private val pickImageLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            if (uri != null) {
                val savedPath = saveImageToInternalStorage(uri)
                if (savedPath != null) {
                    binding.etImageUrl.setText(savedPath)
                    Toast.makeText(this, "Foto berhasil disimpan ke penyimpanan aplikasi!", Toast.LENGTH_SHORT).show()
                } else {
                    binding.etImageUrl.setText(uri.toString())
                    Toast.makeText(this, "Foto berhasil dipilih!", Toast.LENGTH_SHORT).show()
                }
            }
        }

    private fun saveImageToInternalStorage(uri: Uri): String? {
        return try {
            val inputStream = contentResolver.openInputStream(uri) ?: return null
            val originalBitmap = BitmapFactory.decodeStream(inputStream)
            inputStream.close()
            if (originalBitmap == null) return null

            val scaledBitmap = scaleBitmapIfNeeded(originalBitmap, 1200)
            val fileName = "wisata_img_${System.currentTimeMillis()}.jpg"
            val file = File(filesDir, fileName)
            val outputStream = FileOutputStream(file)
            scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 85, outputStream)
            outputStream.flush()
            outputStream.close()
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun scaleBitmapIfNeeded(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        if (width <= maxDimension && height <= maxDimension) return bitmap
        val ratio = width.toFloat() / height.toFloat()
        val newWidth: Int
        val newHeight: Int
        if (width > height) {
            newWidth = maxDimension
            newHeight = (maxDimension / ratio).toInt()
        } else {
            newHeight = maxDimension
            newWidth = (maxDimension * ratio).toInt()
        }
        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditWisataBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        @Suppress("DEPRECATION")
        editingWisata = intent.getSerializableExtra(EXTRA_WISATA) as? Wisata

        setupToolbar()
        setupDropdown()
        populateDataIfEditing()

        binding.btnPickImage.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        binding.btnSave.setOnClickListener {
            saveWisata()
        }
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener { finish() }
        val titleRes = if (editingWisata != null) R.string.title_edit_wisata else R.string.title_add_wisata
        binding.toolbar.title = getString(titleRes)
    }

    private fun setupDropdown() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, categories)
        binding.actKategori.setAdapter(adapter)
    }

    private fun populateDataIfEditing() {
        val w = editingWisata ?: return
        binding.etNama.setText(w.nama)
        binding.actKategori.setText(w.kategori, false)
        binding.etLokasi.setText(w.lokasi)
        binding.etLat.setText(w.latitude.toString())
        binding.etLng.setText(w.longitude.toString())
        binding.etImageUrl.setText(w.imageUrl)
        binding.etRating.setText(w.rating.toString())
        binding.etHarga.setText(w.hargaTiket)
        binding.etJam.setText(w.jamBuka)
        binding.etDeskripsi.setText(w.deskripsi)
    }

    private fun saveWisata() {
        val nama = binding.etNama.text.toString().trim()
        val kategori = binding.actKategori.text.toString().trim()
        val lokasi = binding.etLokasi.text.toString().trim()
        val latStr = binding.etLat.text.toString().trim()
        val lngStr = binding.etLng.text.toString().trim()
        val imageUrl = binding.etImageUrl.text.toString().trim()
        val ratingStr = binding.etRating.text.toString().trim()
        val harga = binding.etHarga.text.toString().trim()
        val jam = binding.etJam.text.toString().trim()
        val deskripsi = binding.etDeskripsi.text.toString().trim()

        var isValid = true

        if (nama.isEmpty()) {
            binding.tilNama.error = getString(R.string.err_empty_field)
            isValid = false
        } else {
            binding.tilNama.error = null
        }

        if (kategori.isEmpty()) {
            binding.tilKategori.error = getString(R.string.err_empty_field)
            isValid = false
        } else {
            binding.tilKategori.error = null
        }

        if (lokasi.isEmpty()) {
            binding.tilLokasi.error = getString(R.string.err_empty_field)
            isValid = false
        } else {
            binding.tilLokasi.error = null
        }

        if (deskripsi.isEmpty()) {
            binding.tilDeskripsi.error = getString(R.string.err_empty_field)
            isValid = false
        } else {
            binding.tilDeskripsi.error = null
        }

        if (!isValid) return

        val lat = latStr.toDoubleOrNull() ?: -4.6224
        val lng = lngStr.toDoubleOrNull() ?: 96.8837
        val rating = ratingStr.toDoubleOrNull() ?: 4.5
        val finalHarga = if (harga.isEmpty()) "Gratis" else harga
        val finalJam = if (jam.isEmpty()) "24 Jam" else jam

        val newOrUpdated = Wisata(
            id = editingWisata?.id ?: 0,
            nama = nama,
            kategori = kategori,
            deskripsi = deskripsi,
            lokasi = lokasi,
            latitude = lat,
            longitude = lng,
            imageUrl = imageUrl.ifEmpty { "img_danau_laut_tawar" },
            rating = rating,
            hargaTiket = finalHarga,
            jamBuka = finalJam
        )

        if (editingWisata != null) {
            val count = dbHelper.updateWisata(newOrUpdated)
            if (count > 0) {
                Toast.makeText(this, getString(R.string.msg_wisata_updated), Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Gagal memperbarui data", Toast.LENGTH_SHORT).show()
            }
        } else {
            val id = dbHelper.insertWisata(newOrUpdated)
            if (id > 0) {
                Toast.makeText(this, getString(R.string.msg_wisata_added), Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Gagal menyimpan data", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

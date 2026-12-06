package com.example.exploretakengon.ui.wisata

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.exploretakengon.R
import com.example.exploretakengon.data.db.DatabaseHelper
import com.example.exploretakengon.data.model.Wisata
import com.example.exploretakengon.data.pref.SessionManager
import com.example.exploretakengon.databinding.ActivityWisataDetailBinding
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

class WisataDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_WISATA = "extra_wisata"
    }

    private lateinit var binding: ActivityWisataDetailBinding
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var sessionManager: SessionManager

    private var wisata: Wisata? = null
    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWisataDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)
        sessionManager = SessionManager(this)

        @Suppress("DEPRECATION")
        wisata = intent.getSerializableExtra(EXTRA_WISATA) as? Wisata

        if (wisata == null) {
            Toast.makeText(this, "Data wisata tidak ditemukan", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupToolbar()
        bindData()
        setupListeners()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
        binding.collapsingToolbar.title = wisata?.nama ?: getString(R.string.title_detail)
    }

    private fun bindData() {
        val w = wisata ?: return

        binding.tvNamaWisata.text = w.nama
        binding.tvCategoryBadge.text = w.kategori
        binding.tvRating.text = w.rating.toString()
        binding.tvLokasi.text = w.lokasi
        binding.tvJamBuka.text = w.jamBuka
        binding.tvHargaTiket.text = w.hargaTiket
        binding.tvDeskripsi.text = w.deskripsi

        updateFavoriteIcon(w.isFavorite)

        // Load Header Image
        loadImage(w.imageUrl)

        // Show/Hide Admin Action Buttons
        if (sessionManager.isAdmin()) {
            binding.layoutAdminActions.visibility = View.VISIBLE
        } else {
            binding.layoutAdminActions.visibility = View.GONE
        }
    }

    private fun updateFavoriteIcon(isFav: Boolean) {
        val iconRes = if (isFav) R.drawable.ic_favorite else R.drawable.ic_favorite_border
        binding.btnFavDetail.setImageResource(iconRes)
    }

    private fun loadImage(urlStr: String) {
        binding.imgDetailHeader.setImageResource(R.drawable.ic_image_placeholder)
        if (urlStr.startsWith("/") || urlStr.startsWith("file://")) {
            executor.execute {
                try {
                    val filePath = if (urlStr.startsWith("file://")) Uri.parse(urlStr).path!! else urlStr
                    val file = File(filePath)
                    if (file.exists()) {
                        val bitmap = decodeSampledBitmap(file.absolutePath, 1200, 1200)
                        if (bitmap != null) {
                            mainHandler.post { binding.imgDetailHeader.setImageBitmap(bitmap) }
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        } else if (urlStr.startsWith("content://")) {
            executor.execute {
                try {
                    val uri = Uri.parse(urlStr)
                    val bitmap = decodeSampledBitmapFromStream(this, uri, 1200, 1200)
                    if (bitmap != null) {
                        mainHandler.post { binding.imgDetailHeader.setImageBitmap(bitmap) }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        } else if (urlStr.startsWith("http")) {
            executor.execute {
                try {
                    var conn = URL(urlStr).openConnection() as HttpURLConnection
                    conn.connectTimeout = 8000
                    conn.readTimeout = 8000
                    conn.instanceFollowRedirects = true
                    conn.setRequestProperty("User-Agent", "Mozilla/5.0")

                    val status = conn.responseCode
                    if (status == HttpURLConnection.HTTP_MOVED_TEMP || status == HttpURLConnection.HTTP_MOVED_PERM || status == HttpURLConnection.HTTP_SEE_OTHER) {
                        val newUrl = conn.getHeaderField("Location")
                        conn.disconnect()
                        conn = URL(newUrl).openConnection() as HttpURLConnection
                        conn.setRequestProperty("User-Agent", "Mozilla/5.0")
                    }

                    val input = conn.inputStream
                    val options = BitmapFactory.Options().apply {
                        inSampleSize = 2
                    }
                    val bitmap = BitmapFactory.decodeStream(input, null, options)
                    conn.disconnect()
                    if (bitmap != null) {
                        mainHandler.post {
                            binding.imgDetailHeader.setImageBitmap(bitmap)
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        } else if (urlStr.isNotEmpty()) {
            val resId = resources.getIdentifier(urlStr, "drawable", packageName)
            if (resId != 0) {
                binding.imgDetailHeader.setImageResource(resId)
            }
        }
    }

    private fun decodeSampledBitmap(filePath: String, reqWidth: Int, reqHeight: Int): Bitmap? {
        return try {
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeFile(filePath, options)
            options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight)
            options.inJustDecodeBounds = false
            BitmapFactory.decodeFile(filePath, options)
        } catch (e: Exception) {
            null
        }
    }

    private fun decodeSampledBitmapFromStream(context: Context, uri: Uri, reqWidth: Int, reqHeight: Int): Bitmap? {
        return try {
            var input = context.contentResolver.openInputStream(uri) ?: return null
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeStream(input, null, options)
            input.close()

            options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight)
            options.inJustDecodeBounds = false

            input = context.contentResolver.openInputStream(uri) ?: return null
            val bitmap = BitmapFactory.decodeStream(input, null, options)
            input.close()
            bitmap
        } catch (e: Exception) {
            null
        }
    }

    private fun calculateInSampleSize(options: BitmapFactory.Options, reqWidth: Int, reqHeight: Int): Int {
        val (height: Int, width: Int) = options.outHeight to options.outWidth
        var inSampleSize = 1
        if (height > reqHeight || width > reqWidth) {
            val halfHeight: Int = height / 2
            val halfWidth: Int = width / 2
            while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }

    private fun setupListeners() {
        binding.btnOpenMaps.setOnClickListener {
            openGoogleMaps()
        }

        binding.btnFavDetail.setOnClickListener {
            val w = wisata ?: return@setOnClickListener
            w.isFavorite = dbHelper.toggleFavorite(sessionManager.getUserId(), w.id)
            updateFavoriteIcon(w.isFavorite)
            val msg = if (w.isFavorite) "Ditambahkan ke favorit" else "Dihapus dari favorit"
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }

        binding.btnEdit.setOnClickListener {
            val w = wisata ?: return@setOnClickListener
            val intent = Intent(this, AddEditWisataActivity::class.java).apply {
                putExtra(AddEditWisataActivity.EXTRA_WISATA, w)
            }
            startActivity(intent)
            finish()
        }

        binding.btnDelete.setOnClickListener {
            showDeleteConfirmationDialog()
        }
    }

    private fun openGoogleMaps() {
        val w = wisata ?: return
        val dirUri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=${w.latitude},${w.longitude}")
        val mapIntent = Intent(Intent.ACTION_VIEW, dirUri).apply {
            setPackage("com.google.android.apps.maps")
        }

        if (mapIntent.resolveActivity(packageManager) != null) {
            startActivity(mapIntent)
        } else {
            // Fallback to Web Browser Google Maps Directions
            startActivity(Intent(Intent.ACTION_VIEW, dirUri))
        }
    }

    private fun showDeleteConfirmationDialog() {
        val w = wisata ?: return
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.confirm_delete_title))
            .setMessage(getString(R.string.confirm_delete_msg))
            .setPositiveButton(getString(R.string.btn_yes_delete)) { _, _ ->
                val result = dbHelper.deleteWisata(w.id)
                if (result > 0) {
                    Toast.makeText(this, getString(R.string.msg_wisata_deleted), Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, "Gagal menghapus wisata", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(getString(R.string.btn_cancel), null)
            .show()
    }
}

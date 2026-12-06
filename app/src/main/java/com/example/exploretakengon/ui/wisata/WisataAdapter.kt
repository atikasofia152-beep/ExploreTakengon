package com.example.exploretakengon.ui.wisata

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.exploretakengon.R
import com.example.exploretakengon.data.model.Wisata
import com.example.exploretakengon.databinding.ItemWisataBinding
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

class WisataAdapter(
    private val onItemClick: (Wisata) -> Unit,
    private val onFavoriteClick: (Wisata) -> Unit
) : RecyclerView.Adapter<WisataAdapter.WisataViewHolder>() {

    private val listWisata = mutableListOf<Wisata>()
    private val executor = Executors.newFixedThreadPool(4)
    private val mainHandler = Handler(Looper.getMainLooper())

    fun submitList(newList: List<Wisata>) {
        listWisata.clear()
        listWisata.addAll(newList)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WisataViewHolder {
        val binding = ItemWisataBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return WisataViewHolder(binding)
    }

    override fun onBindViewHolder(holder: WisataViewHolder, position: Int) {
        holder.bind(listWisata[position])
    }

    override fun getItemCount(): Int = listWisata.size

    inner class WisataViewHolder(private val binding: ItemWisataBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(wisata: Wisata) {
            binding.tvNamaWisata.text = wisata.nama
            binding.tvCategoryBadge.text = wisata.kategori
            binding.tvLokasi.text = wisata.lokasi
            binding.tvRating.text = wisata.rating.toString()
            binding.tvHarga.text = wisata.hargaTiket

            val context = binding.root.context
            updateFavoriteIcon(wisata.isFavorite, context)

            // Load Image
            loadImage(wisata.imageUrl, context)

            binding.root.setOnClickListener {
                onItemClick(wisata)
            }

            binding.btnFav.setOnClickListener {
                wisata.isFavorite = !wisata.isFavorite
                updateFavoriteIcon(wisata.isFavorite, context)
                onFavoriteClick(wisata)
            }
        }

        private fun updateFavoriteIcon(isFav: Boolean, context: Context) {
            val iconRes = if (isFav) R.drawable.ic_favorite else R.drawable.ic_favorite_border
            binding.btnFav.setImageResource(iconRes)
        }

        private fun loadImage(urlStr: String, context: Context) {
            binding.imgWisata.setImageResource(R.drawable.ic_image_placeholder)
            if (urlStr.startsWith("/") || urlStr.startsWith("file://")) {
                executor.execute {
                    try {
                        val filePath = if (urlStr.startsWith("file://")) Uri.parse(urlStr).path!! else urlStr
                        val file = File(filePath)
                        if (file.exists()) {
                            val bitmap = decodeSampledBitmap(file.absolutePath, 800, 800)
                            if (bitmap != null) {
                                mainHandler.post { binding.imgWisata.setImageBitmap(bitmap) }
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
                        val bitmap = decodeSampledBitmapFromStream(context, uri, 800, 800)
                        if (bitmap != null) {
                            mainHandler.post { binding.imgWisata.setImageBitmap(bitmap) }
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
                        
                        var status = conn.responseCode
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
                                binding.imgWisata.setImageBitmap(bitmap)
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            } else if (urlStr.isNotEmpty()) {
                val resId = context.resources.getIdentifier(urlStr, "drawable", context.packageName)
                if (resId != 0) {
                    binding.imgWisata.setImageResource(resId)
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
    }
}

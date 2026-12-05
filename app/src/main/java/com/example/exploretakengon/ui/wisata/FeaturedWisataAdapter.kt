package com.example.exploretakengon.ui.wisata

import android.content.Context
import android.graphics.BitmapFactory
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.exploretakengon.R
import com.example.exploretakengon.data.model.Wisata
import com.example.exploretakengon.databinding.ItemFeaturedWisataBinding
import java.net.URL
import java.util.concurrent.Executors

class FeaturedWisataAdapter(
    private val onItemClick: (Wisata) -> Unit
) : RecyclerView.Adapter<FeaturedWisataAdapter.FeaturedViewHolder>() {

    private val listWisata = mutableListOf<Wisata>()
    private val executor = Executors.newFixedThreadPool(3)
    private val mainHandler = Handler(Looper.getMainLooper())

    fun submitList(newList: List<Wisata>) {
        listWisata.clear()
        listWisata.addAll(newList)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FeaturedViewHolder {
        val binding = ItemFeaturedWisataBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FeaturedViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FeaturedViewHolder, position: Int) {
        holder.bind(listWisata[position])
    }

    override fun getItemCount(): Int = listWisata.size

    inner class FeaturedViewHolder(private val binding: ItemFeaturedWisataBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(wisata: Wisata) {
            binding.tvNamaWisata.text = wisata.nama
            binding.tvCategoryBadge.text = wisata.kategori
            binding.tvLokasi.text = wisata.lokasi
            binding.tvRating.text = wisata.rating.toString()

            val context = binding.root.context
            loadImage(wisata.imageUrl, context)

            binding.root.setOnClickListener {
                onItemClick(wisata)
            }
        }

        private fun loadImage(urlStr: String, context: Context) {
            binding.imgFeatured.setImageResource(R.drawable.ic_image_placeholder)
            if (urlStr.startsWith("/") || urlStr.startsWith("file://")) {
                executor.execute {
                    try {
                        val filePath = if (urlStr.startsWith("file://")) android.net.Uri.parse(urlStr).path!! else urlStr
                        val file = java.io.File(filePath)
                        if (file.exists()) {
                            val bitmap = BitmapFactory.decodeFile(file.absolutePath)
                            if (bitmap != null) {
                                mainHandler.post { binding.imgFeatured.setImageBitmap(bitmap) }
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            } else if (urlStr.startsWith("content://")) {
                executor.execute {
                    try {
                        val uri = android.net.Uri.parse(urlStr)
                        val input = context.contentResolver.openInputStream(uri)
                        val bitmap = BitmapFactory.decodeStream(input)
                        input?.close()
                        if (bitmap != null) {
                            mainHandler.post { binding.imgFeatured.setImageBitmap(bitmap) }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            } else if (urlStr.startsWith("http")) {
                executor.execute {
                    try {
                        val conn = URL(urlStr).openConnection() as java.net.HttpURLConnection
                        conn.connectTimeout = 5000
                        conn.readTimeout = 5000
                        conn.setRequestProperty("User-Agent", "Mozilla/5.0")
                        val input = conn.inputStream
                        val bitmap = BitmapFactory.decodeStream(input)
                        conn.disconnect()
                        if (bitmap != null) {
                            mainHandler.post {
                                binding.imgFeatured.setImageBitmap(bitmap)
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            } else if (urlStr.isNotEmpty()) {
                val resId = context.resources.getIdentifier(urlStr, "drawable", context.packageName)
                if (resId != 0) {
                    binding.imgFeatured.setImageResource(resId)
                }
            }
        }
    }
}

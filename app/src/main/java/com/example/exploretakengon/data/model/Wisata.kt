package com.example.exploretakengon.data.model

import java.io.Serializable

data class Wisata(
    val id: Long = 0,
    val nama: String,
    val kategori: String,
    val deskripsi: String,
    val lokasi: String,
    val latitude: Double,
    val longitude: Double,
    val imageUrl: String,
    val rating: Double,
    val hargaTiket: String,
    val jamBuka: String,
    var isFavorite: Boolean = false
) : Serializable

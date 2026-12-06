package com.example.exploretakengon.data.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.exploretakengon.data.model.User
import com.example.exploretakengon.data.model.Wisata
import com.example.exploretakengon.data.pref.SessionManager

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "ExploreTakengon.db"
        private const val DATABASE_VERSION = 6

        // Table Users
        private const val TABLE_USERS = "users"
        private const val KEY_USER_ID = "id"
        private const val KEY_USER_NAME = "username"
        private const val KEY_USER_EMAIL = "email"
        private const val KEY_USER_PASSWORD = "password"
        private const val KEY_USER_ROLE = "role"

        // Table Wisata
        private const val TABLE_WISATA = "wisata"
        private const val KEY_WISATA_ID = "id"
        private const val KEY_WISATA_NAMA = "nama"
        private const val KEY_WISATA_KATEGORI = "kategori"
        private const val KEY_WISATA_DESKRIPSI = "deskripsi"
        private const val KEY_WISATA_LOKASI = "lokasi"
        private const val KEY_WISATA_LAT = "latitude"
        private const val KEY_WISATA_LNG = "longitude"
        private const val KEY_WISATA_IMAGE = "imageUrl"
        private const val KEY_WISATA_RATING = "rating"
        private const val KEY_WISATA_HARGA = "hargaTiket"
        private const val KEY_WISATA_JAM = "jamBuka"

        // Table Favorites
        private const val TABLE_FAVORITES = "favorites"
        private const val KEY_FAV_USER_ID = "user_id"
        private const val KEY_FAV_WISATA_ID = "wisata_id"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTableUsers = ("CREATE TABLE " + TABLE_USERS + "("
                + KEY_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_USER_NAME + " TEXT UNIQUE,"
                + KEY_USER_EMAIL + " TEXT,"
                + KEY_USER_PASSWORD + " TEXT,"
                + KEY_USER_ROLE + " TEXT" + ")")

        val createTableWisata = ("CREATE TABLE " + TABLE_WISATA + "("
                + KEY_WISATA_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_WISATA_NAMA + " TEXT,"
                + KEY_WISATA_KATEGORI + " TEXT,"
                + KEY_WISATA_DESKRIPSI + " TEXT,"
                + KEY_WISATA_LOKASI + " TEXT,"
                + KEY_WISATA_LAT + " REAL,"
                + KEY_WISATA_LNG + " REAL,"
                + KEY_WISATA_IMAGE + " TEXT,"
                + KEY_WISATA_RATING + " REAL,"
                + KEY_WISATA_HARGA + " TEXT,"
                + KEY_WISATA_JAM + " TEXT" + ")")

        val createTableFav = ("CREATE TABLE " + TABLE_FAVORITES + "("
                + KEY_FAV_USER_ID + " INTEGER,"
                + KEY_FAV_WISATA_ID + " INTEGER,"
                + "PRIMARY KEY (" + KEY_FAV_USER_ID + ", " + KEY_FAV_WISATA_ID + "))")

        db.execSQL(createTableUsers)
        db.execSQL(createTableWisata)
        db.execSQL(createTableFav)

        seedInitialData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_WISATA")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_FAVORITES")
        onCreate(db)
    }

    private fun seedInitialData(db: SQLiteDatabase) {
        // Preset Admin Account
        val adminValues = ContentValues().apply {
            put(KEY_USER_NAME, "admin")
            put(KEY_USER_EMAIL, "admin@exploretakengon.id")
            put(KEY_USER_PASSWORD, "admin123")
            put(KEY_USER_ROLE, SessionManager.ROLE_ADMIN)
        }
        db.insert(TABLE_USERS, null, adminValues)

        // Preset User Account
        val userValues = ContentValues().apply {
            put(KEY_USER_NAME, "user")
            put(KEY_USER_EMAIL, "user@exploretakengon.id")
            put(KEY_USER_PASSWORD, "user123")
            put(KEY_USER_ROLE, SessionManager.ROLE_USER)
        }
        db.insert(TABLE_USERS, null, userValues)

        // Prepopulate Takengon Tourist Spots
        val sampleList = listOf(
            Wisata(
                nama = "Danau Laut Tawar",
                kategori = "Danau & Air",
                deskripsi = "Danau megah seluas 5.471 hektar di Dataran Tinggi Gayo yang dikelilingi perbukitan hijau nan asri. Merupakan ikon utama pariwisata Kabupaten Aceh Tengah dengan pemandangan alami serta habitat ikan depik khas Takengon.",
                lokasi = "Kec. Lut Tawar, Kabupaten Aceh Tengah, Aceh",
                latitude = -4.6224,
                longitude = 96.8837,
                imageUrl = "https://images.unsplash.com/photo-1506744038136-46273834b3fb?w=800",
                rating = 4.8,
                hargaTiket = "Gratis",
                jamBuka = "24 Jam"
            ),
            Wisata(
                nama = "Pantan Terong",
                kategori = "Pegunungan",
                deskripsi = "Puncak bukit yang menawarkan panorama 360 derajat Kota Takengon dan Danau Laut Tawar dari ketinggian 1.830 mdpl. Tempat terbaik untuk menikmati pemandangan laut tawar dari atas awan.",
                lokasi = "Kec. Bebesen, Kabupaten Aceh Tengah, Aceh",
                latitude = -4.6361,
                longitude = 96.8206,
                imageUrl = "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?w=800",
                rating = 4.7,
                hargaTiket = "Rp 10.000",
                jamBuka = "07.00 - 18.00 WIB"
            ),
            Wisata(
                nama = "Bur Telege",
                kategori = "Pegunungan",
                deskripsi = "Bukit wisata populer dengan spot foto kekinian, ayunan bukit, taman bunga, dan tempat bersantai berlatar belakang keindahan pemandangan Danau Laut Tawar.",
                lokasi = "Kampung Bale, Kec. Lut Tawar, Aceh Tengah",
                latitude = -4.6288,
                longitude = 96.8489,
                imageUrl = "https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?w=800",
                rating = 4.6,
                hargaTiket = "Rp 5.000",
                jamBuka = "08.00 - 18.00 WIB"
            ),
            Wisata(
                nama = "Air Terjun Mengaya",
                kategori = "Danau & Air",
                deskripsi = "Air terjun alami tersembunyi dengan gemercik air pegunungan yang jernih dan udara segar di lereng bukit perbatasan Danau Laut Tawar.",
                lokasi = "Desa Mengaya, Kec. Bintang, Aceh Tengah",
                latitude = -4.5950,
                longitude = 96.9380,
                imageUrl = "https://images.unsplash.com/photo-1432405972618-c60b0225b8f9?w=800",
                rating = 4.5,
                hargaTiket = "Rp 10.000",
                jamBuka = "08.00 - 17.00 WIB"
            ),
            Wisata(
                nama = "Dermaga Lukup Badak",
                kategori = "Danau & Air",
                deskripsi = "Destinasi wisata arung jeram (rafting) keluarga dan tempat bersantai di pinggir sungai Peusangan yang jernih dengan pemandangan kebun kopi.",
                lokasi = "Pegasing, Kabupaten Aceh Tengah, Aceh",
                latitude = -4.6083,
                longitude = 96.8372,
                imageUrl = "https://images.unsplash.com/photo-1544551763-46a013bb70d5?w=800",
                rating = 4.8,
                hargaTiket = "Rp 50.000 (Rafting)",
                jamBuka = "08.30 - 17.30 WIB"
            ),
            Wisata(
                nama = "Goa Loyang Kutu",
                kategori = "Sejarah & Budaya",
                deskripsi = "Gua alam bersejarah yang memiliki stalaktit dan stalagmit indah serta cerita legenda sejarah suku Gayo masa lampau.",
                lokasi = "Kec. Kebayakan, Aceh Tengah",
                latitude = -4.6475,
                longitude = 96.8621,
                imageUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=800",
                rating = 4.4,
                hargaTiket = "Rp 5.000",
                jamBuka = "08.00 - 16.00 WIB"
            ),
            Wisata(
                nama = "Agrowisata Kebun Kopi Gayo",
                kategori = "Agrowisata",
                deskripsi = "Wisata edukasi pemetikan dan pengolahan biji kopi Gayo bernilai internasional langsung dari kebun kopi organik di Takengon.",
                lokasi = "Pegasing, Kabupaten Aceh Tengah, Aceh",
                latitude = -4.5800,
                longitude = 96.8100,
                imageUrl = "https://images.unsplash.com/photo-1514432324607-a09d9b4aefdd?w=800",
                rating = 4.9,
                hargaTiket = "Rp 20.000",
                jamBuka = "08.00 - 17.00 WIB"
            ),
            Wisata(
                nama = "Cafe Tujuh Semeja",
                kategori = "Kuliner & Cafe",
                deskripsi = "Cafe dan tempat nongkrong populer di tepi Danau Laut Tawar dengan pemandangan danau nan indah, menyajikan sajian kopi Gayo autentik dan makanan khas Takengon.",
                lokasi = "Mendale, Kec. Kebayakan, Kabupaten Aceh Tengah, Aceh",
                latitude = -4.6275,
                longitude = 96.8640,
                imageUrl = "https://images.unsplash.com/photo-1554118811-1e0d58224f24?w=800",
                rating = 4.7,
                hargaTiket = "Rp 15.000 - Rp 50.000",
                jamBuka = "09.00 - 23.00 WIB"
            ),
            Wisata(
                nama = "Teluk Mendale",
                kategori = "Danau & Air",
                deskripsi = "Destinasi wisata tepi Danau Laut Tawar di Mendale dengan dermaga kayu ikonik, spot foto estetis, serta pemandangan teluk dan danau jernih berlatar pegunungan.",
                lokasi = "Mendale, Kec. Kebayakan, Kabupaten Aceh Tengah, Aceh",
                latitude = -4.6292,
                longitude = 96.8655,
                imageUrl = "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=800",
                rating = 4.8,
                hargaTiket = "Rp 5.000",
                jamBuka = "08.00 - 18.00 WIB"
            ),
            Wisata(
                nama = "HUG Coffee & Nature",
                kategori = "Kuliner & Cafe",
                deskripsi = "Destinasi tempat bersantai dan cafe outdoor kekinian berkonsep alam pegunungan di Takengon dengan suasana sejuk khas Dataran Tinggi Gayo.",
                lokasi = "Kec. Bebesen, Kabupaten Aceh Tengah, Aceh",
                latitude = -4.6310,
                longitude = 96.8290,
                imageUrl = "https://images.unsplash.com/photo-1495474472287-4d71bcdd2085?w=800",
                rating = 4.7,
                hargaTiket = "Rp 20.000 - Rp 45.000",
                jamBuka = "10.00 - 22.00 WIB"
            )
        )

        for (w in sampleList) {
            val values = ContentValues().apply {
                put(KEY_WISATA_NAMA, w.nama)
                put(KEY_WISATA_KATEGORI, w.kategori)
                put(KEY_WISATA_DESKRIPSI, w.deskripsi)
                put(KEY_WISATA_LOKASI, w.lokasi)
                put(KEY_WISATA_LAT, w.latitude)
                put(KEY_WISATA_LNG, w.longitude)
                put(KEY_WISATA_IMAGE, w.imageUrl)
                put(KEY_WISATA_RATING, w.rating)
                put(KEY_WISATA_HARGA, w.hargaTiket)
                put(KEY_WISATA_JAM, w.jamBuka)
            }
            db.insert(TABLE_WISATA, null, values)
        }
    }

    // --- USER QUERIES ---
    fun registerUser(user: User, passwordRaw: String): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(KEY_USER_NAME, user.username)
            put(KEY_USER_EMAIL, user.email)
            put(KEY_USER_PASSWORD, passwordRaw)
            put(KEY_USER_ROLE, user.role)
        }
        return db.insert(TABLE_USERS, null, values)
    }

    fun loginUser(username: String, passwordRaw: String): User? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            arrayOf(KEY_USER_ID, KEY_USER_NAME, KEY_USER_EMAIL, KEY_USER_ROLE),
            "$KEY_USER_NAME=? AND $KEY_USER_PASSWORD=?",
            arrayOf(username, passwordRaw),
            null, null, null
        )

        var user: User? = null
        if (cursor.moveToFirst()) {
            val id = cursor.getLong(cursor.getColumnIndexOrThrow(KEY_USER_ID))
            val uname = cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_NAME))
            val email = cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_EMAIL))
            val role = cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_ROLE))
            user = User(id, uname, email, role)
        }
        cursor.close()
        return user
    }

    fun isUsernameTaken(username: String): Boolean {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            arrayOf(KEY_USER_ID),
            "$KEY_USER_NAME=?",
            arrayOf(username),
            null, null, null
        )
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }

    // --- WISATA QUERIES (CRUD) ---
    fun insertWisata(wisata: Wisata): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(KEY_WISATA_NAMA, wisata.nama)
            put(KEY_WISATA_KATEGORI, wisata.kategori)
            put(KEY_WISATA_DESKRIPSI, wisata.deskripsi)
            put(KEY_WISATA_LOKASI, wisata.lokasi)
            put(KEY_WISATA_LAT, wisata.latitude)
            put(KEY_WISATA_LNG, wisata.longitude)
            put(KEY_WISATA_IMAGE, wisata.imageUrl)
            put(KEY_WISATA_RATING, wisata.rating)
            put(KEY_WISATA_HARGA, wisata.hargaTiket)
            put(KEY_WISATA_JAM, wisata.jamBuka)
        }
        return db.insert(TABLE_WISATA, null, values)
    }

    fun updateWisata(wisata: Wisata): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(KEY_WISATA_NAMA, wisata.nama)
            put(KEY_WISATA_KATEGORI, wisata.kategori)
            put(KEY_WISATA_DESKRIPSI, wisata.deskripsi)
            put(KEY_WISATA_LOKASI, wisata.lokasi)
            put(KEY_WISATA_LAT, wisata.latitude)
            put(KEY_WISATA_LNG, wisata.longitude)
            put(KEY_WISATA_IMAGE, wisata.imageUrl)
            put(KEY_WISATA_RATING, wisata.rating)
            put(KEY_WISATA_HARGA, wisata.hargaTiket)
            put(KEY_WISATA_JAM, wisata.jamBuka)
        }
        return db.update(TABLE_WISATA, values, "$KEY_WISATA_ID=?", arrayOf(wisata.id.toString()))
    }

    fun deleteWisata(id: Long): Int {
        val db = writableDatabase
        db.delete(TABLE_FAVORITES, "$KEY_FAV_WISATA_ID=?", arrayOf(id.toString()))
        return db.delete(TABLE_WISATA, "$KEY_WISATA_ID=?", arrayOf(id.toString()))
    }

    fun getAllWisata(userId: Long, searchQuery: String = "", kategori: String = "Semua"): List<Wisata> {
        val list = mutableListOf<Wisata>()
        val db = readableDatabase

        var selection = "1=1"
        val selectionArgs = mutableListOf<String>()

        if (searchQuery.isNotEmpty()) {
            selection += " AND ($KEY_WISATA_NAMA LIKE ? OR $KEY_WISATA_DESKRIPSI LIKE ? OR $KEY_WISATA_LOKASI LIKE ?)"
            val q = "%$searchQuery%"
            selectionArgs.add(q)
            selectionArgs.add(q)
            selectionArgs.add(q)
        }

        if (kategori.isNotEmpty() && kategori != "Semua") {
            selection += " AND $KEY_WISATA_KATEGORI=?"
            selectionArgs.add(kategori)
        }

        val cursor = db.query(
            TABLE_WISATA,
            null,
            selection,
            selectionArgs.toTypedArray(),
            null, null,
            "$KEY_WISATA_ID DESC"
        )

        val favIds = getFavoriteWisataIds(userId)

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow(KEY_WISATA_ID))
                val nama = cursor.getString(cursor.getColumnIndexOrThrow(KEY_WISATA_NAMA))
                val kat = cursor.getString(cursor.getColumnIndexOrThrow(KEY_WISATA_KATEGORI))
                val desk = cursor.getString(cursor.getColumnIndexOrThrow(KEY_WISATA_DESKRIPSI))
                val lok = cursor.getString(cursor.getColumnIndexOrThrow(KEY_WISATA_LOKASI))
                val lat = cursor.getDouble(cursor.getColumnIndexOrThrow(KEY_WISATA_LAT))
                val lng = cursor.getDouble(cursor.getColumnIndexOrThrow(KEY_WISATA_LNG))
                val img = cursor.getString(cursor.getColumnIndexOrThrow(KEY_WISATA_IMAGE))
                val rate = cursor.getDouble(cursor.getColumnIndexOrThrow(KEY_WISATA_RATING))
                val harga = cursor.getString(cursor.getColumnIndexOrThrow(KEY_WISATA_HARGA))
                val jam = cursor.getString(cursor.getColumnIndexOrThrow(KEY_WISATA_JAM))

                val isFav = favIds.contains(id)

                list.add(
                    Wisata(
                        id = id,
                        nama = nama,
                        kategori = kat,
                        deskripsi = desk,
                        lokasi = lok,
                        latitude = lat,
                        longitude = lng,
                        imageUrl = img,
                        rating = rate,
                        hargaTiket = harga,
                        jamBuka = jam,
                        isFavorite = isFav
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun getFavoriteWisata(userId: Long): List<Wisata> {
        val all = getAllWisata(userId)
        return all.filter { it.isFavorite }
    }

    private fun getFavoriteWisataIds(userId: Long): Set<Long> {
        val set = mutableSetOf<Long>()
        if (userId <= 0) return set
        val db = readableDatabase
        val cursor = db.query(
            TABLE_FAVORITES,
            arrayOf(KEY_FAV_WISATA_ID),
            "$KEY_FAV_USER_ID=?",
            arrayOf(userId.toString()),
            null, null, null
        )
        if (cursor.moveToFirst()) {
            do {
                set.add(cursor.getLong(cursor.getColumnIndexOrThrow(KEY_FAV_WISATA_ID)))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return set
    }

    fun toggleFavorite(userId: Long, wisataId: Long): Boolean {
        val db = writableDatabase
        val favs = getFavoriteWisataIds(userId)
        return if (favs.contains(wisataId)) {
            db.delete(
                TABLE_FAVORITES,
                "$KEY_FAV_USER_ID=? AND $KEY_FAV_WISATA_ID=?",
                arrayOf(userId.toString(), wisataId.toString())
            )
            false
        } else {
            val values = ContentValues().apply {
                put(KEY_FAV_USER_ID, userId)
                put(KEY_FAV_WISATA_ID, wisataId)
            }
            db.insert(TABLE_FAVORITES, null, values)
            true
        }
    }
}

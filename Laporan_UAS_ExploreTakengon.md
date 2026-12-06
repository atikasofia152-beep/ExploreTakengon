# LAPORAN TUGAS UJIAN AKHIR SEMESTER (UAS)
## MATA KULIAH: MOBILE PROGRAMMING

---

### **IDENTITAS MAHASISWA & PROYEK**
- **Nama Aplikasi:** ExploreTakengon
- **Bahasa Pemrograman:** Kotlin 100%
- **Platform Development:** Android Studio (Android SDK)
- **Database:** SQLite Local Database (`DatabaseHelper`)
- **Arsitektur & UI:** ViewBinding, Material Design 3, Modular Package Structure

---

## **1. DESKRIPSI APLIKASI**
**ExploreTakengon** adalah aplikasi pemandu pariwisata berbasis Android yang dirancang khusus untuk mempromosikan dan mempermudah wisatawan dalam menjelajahi keindahan alam, budaya, dan kuliner khas Kabupaten Aceh Tengah (Takengon, Dataran Tinggi Gayo).

Aplikasi ini menyediakan informasi komprehensif mengenai berbagai destinasi unggulan seperti Danau Laut Tawar, Pantan Terong, Bur Telege, Air Terjun Mengaya, Dermaga Lukup Badak, Goa Loyang Kutu, Kebun Kopi Gayo, serta cafe-cafe populer seperti Cafe Tujuh Semeja, Teluk Mendale, dan HUG Coffee & Nature.

---

## **2. FITUR UTAMA APLIKASI**

### **A. Autentikasi Pengguna & Sesi**
1. **Login:** Memvalidasi kredensial pengguna dan menyimpan sesi aktif secara otomatis menggunakan `SharedPreferences` (`SessionManager`).
2. **Registrasi Akun Baru:** Memungkinkan pendaftaran pengguna baru dengan penentuan Peran/Role (**Wisatawan / User** atau **Pengelola / Admin**).
3. **Logout:** Mengapus sesi login aktif dengan dialog konfirmasi keselamatan.
4. **Akun Preset Uji Coba:**
   - **Admin:** Username `admin` | Password `admin123`
   - **User:** Username `user` | Password `user123`

### **B. Pengelolaan Data Utama (CRUD Wisata - Akses Admin)**
1. **Create (Tambah Wisata):** Form interaktif untuk menambah destinasi baru lengkap dengan judul, kategori, deskripsi, lokasi, titik koordinat GPS, harga tiket, jam operasional, serta pemilih gambar dari Galeri HP.
2. **Read (Tampil Data):** Menampilkan daftar wisata dalam bentuk kartu interaktif (*CardView*) dan *Hero Carousel* destinasi populer di halaman Beranda.
3. **Update (Edit Wisata):** Mengubah data wisata yang sudah ada.
4. **Delete (Hapus Wisata):** Menghapus data wisata dari database lokal dengan dialog konfirmasi (*AlertDialog*).

### **C. Pencarian & Filter Kategori**
1. **Live Search:** Pencarian waktu-nyata berdasarkan nama tempat, lokasi, atau deskripsi.
2. **Filter Chip Kategori:** Menyaring tempat berdasarkan kategori: *Semua*, *Danau & Air*, *Pegunungan*, *Sejarah & Budaya*, *Agrowisata*, dan *Kuliner & Cafe*.
3. **Empty State:** Menampilkan ilustrasi dan teks informatif jika data tidak ditemukan.

### **D. Integrasi Layanan Perangkat (Google Maps)**
- **Tombol Petunjuk Rute Google Maps:** Terintegrasi langsung dengan aplikasi Google Maps menggunakan Intent `geo:` dan koordinat latitude/longitude presisi.

### **E. Wisata Favorit & Profil Pengguna**
1. **Bookmark Favorit:** Menandai dan menyimpan wisata favorit pengguna ke tabel database.
2. **Tab Favorit:** Menampilkan seluruh daftar wisata yang telah difavoritkan.
3. **Halaman Profil:** Menampilkan identitas pengguna, lencana peran (*Role Badge*), serta statistik total wisata favorit.

---

## **3. STRUKTUR DATA & ENTITY RELATIONSHIP DIAGRAM (ERD)**

Aplikasi menggunakan penyimpanan database persisten **SQLite** dengan 3 tabel utama:

```
+------------------------------------+
|               USERS                |
+------------------------------------+
| id          : INTEGER (PK, AUTO)   |
| username    : TEXT (UNIQUE)        |
| email       : TEXT                 |
| password    : TEXT                 |
| role        : TEXT                 |
+------------------------------------+
                  |
                  | 1 : N
                  v
+------------------------------------+          +------------------------------------+
|             FAVORITES              |          |              WISATA                |
+------------------------------------+          +------------------------------------+
| user_id     : INTEGER (PK, FK)     |------->  | id          : INTEGER (PK, AUTO)   |
| wisata_id   : INTEGER (PK, FK)     |          | nama        : TEXT                 |
+------------------------------------+          | kategori    : TEXT                 |
                                                | deskripsi   : TEXT                 |
                                                | lokasi      : TEXT                 |
                                                | latitude    : REAL                 |
                                                | longitude   : REAL                 |
                                                | imageUrl    : TEXT                 |
                                                | rating      : REAL                 |
                                                | hargaTiket  : TEXT                 |
                                                | jamBuka     : TEXT                 |
                                                +------------------------------------+
```

---

## **4. DESIGN & ALUR ALUR SKRIN (UI/UX)**

1. **Halaman Login (`LoginActivity`):**
   - Header aplikasi dengan logo dan tagline.
   - Form TextInputLayout untuk Username & Password.
   - Tombol Login & link ke halaman Registrasi.

2. **Halaman Utama / Beranda (`HomeFragment`):**
   - Header Gradien Hijau Teal (`bg_header_gradient`).
   - Kotak Pencarian (*Search Bar*).
   - *Carousel* Horizontal Destinasi Populer ✨.
   - *Group Chip Filter* Kategori.
   - *RecyclerView* Kartu Wisata.

3. **Halaman Detail Wisata (`WisataDetailActivity`):**
   - Header Foto *CollapsingToolbarLayout*.
   - Badge Kategori, Rating Emas, dan Alamat Lokasi.
   - Tombol Aksi *"Petunjuk Rute di Google Maps"*.
   - Kartu Informasi Jam Operasional & Harga Tiket.
   - Tombol Aksi Admin (*Edit* & *Hapus*) jika login sebagai Admin.

4. **Halaman Favorit (`FavoritesFragment`):**
   - Daftar kartu wisata yang difavoritkan pengguna.
   - Tampilan *Empty State* jika belum ada favorit.

5. **Halaman Profil (`ProfileFragment`):**
   - Avatar Pengguna, Nama, Email, dan Role Badge (*ADMIN/USER*).
   - Kartu Statistik (*Total Favorit* & *Status Peran*).
   - Tombol Logout dengan konfirmasi.

---

## **5. TAUTAN DELIVERABLES**

1. **Link Repository GitHub:** `https://github.com/USERNAME_ANDA/ExploreTakengon`
2. **Link Download Aplikasi (APK):** `https://github.com/USERNAME_ANDA/ExploreTakengon/releases/download/v1.0.0/app-debug.apk`
3. **Link Video Demo:** *(Cantumkan link Google Drive / YouTube video demo 3-5 menit)*

---
*Laporan disusun sebagai dokumen pendamping pengumpulan UAS Mobile Programming.*

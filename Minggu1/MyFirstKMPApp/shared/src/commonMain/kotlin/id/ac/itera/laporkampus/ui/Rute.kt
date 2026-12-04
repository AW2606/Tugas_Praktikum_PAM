package id.ac.itera.laporkampus.ui

import kotlinx.serialization.Serializable

// Rute bertipe untuk Navigation Compose. Setiap tujuan adalah object/class @Serializable,
// sehingga argumen (misalnya id pada RuteDetail) dicek tipenya oleh compiler.

@Serializable
object RuteBeranda

/** Form laporan; argumen opsional dipakai untuk mengisi form dari saran Asisten (P9). */
@Serializable
data class RuteForm(val judul: String = "", val lokasi: String = "", val prioritas: Int = 3)

// PERCOBAAN P5 1.4: kalau @Serializable di bawah ini dihapus, proyek TETAP lolos compile, tetapi
// aplikasi crash saat dijalankan (desktop), tepat ketika NavHost membangun graf di
// composable<RuteDetail> (NavDestinationBuilder.<init>), sebelum layar pertama tampil:
//
//   kotlinx.serialization.SerializationException: Serializer for class 'RuteDetail' is not found.
//   Please ensure that class is marked as '@Serializable' and that the serialization compiler plugin is applied.
//
// Penyebab: Navigation memakai serializer yang dibuat plugin kotlinx.serialization untuk mengubah
// rute bertipe menjadi alamat (pola rute "…RuteDetail/{id}" beserta tipe argumennya) dan
// sebaliknya untuk toRoute(). Tanpa @Serializable, plugin tidak membuat serializer itu.
@Serializable
data class RuteDetail(val id: Int)

@Serializable
object RuteAsisten

@Serializable
object RuteProfil

/** Kumpulan layar demo Pertemuan 3-4 (menu PilihanTombol lama). */
@Serializable
object RuteLatihan

/** Layar demo rute STRING (P5 3.4), berisi NavHost kecil sendiri. */
@Serializable
object RuteDemoString

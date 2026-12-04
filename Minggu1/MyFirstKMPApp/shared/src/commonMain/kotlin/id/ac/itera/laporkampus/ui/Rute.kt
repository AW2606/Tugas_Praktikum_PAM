package id.ac.itera.laporkampus.ui

import kotlinx.serialization.Serializable

// Rute bertipe untuk Navigation Compose. Setiap tujuan adalah object/class @Serializable,
// sehingga argumen (misalnya id pada RuteDetail) dicek tipenya oleh compiler.

@Serializable
object RuteBeranda

@Serializable
object RuteForm

@Serializable
data class RuteDetail(val id: Int)

@Serializable
object RuteAsisten

@Serializable
object RuteProfil

/** Kumpulan layar demo Pertemuan 3-4 (menu PilihanTombol lama). */
@Serializable
object RuteLatihan

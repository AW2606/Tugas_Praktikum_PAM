package id.ac.itera.laporkampus.ai

/**
 * Kunci Gemini sebagai tipe sendiri supaya bisa disediakan Koin dari modul platform (bukan String
 * polos yang mudah tertukar). toString() disamarkan agar kunci tidak pernah tercetak di log.
 */
class KunciGemini(val nilai: String) {
    val kosong: Boolean get() = nilai.isBlank()
    override fun toString() = if (kosong) "KunciGemini(kosong)" else "KunciGemini(***)"
}

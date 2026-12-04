package id.ac.itera.laporkampus.ai

import kotlinx.serialization.Serializable

/**
 * Potongan skema (subset OpenAPI 3.0) untuk generationConfig.responseSchema Gemini. Field yang null
 * tidak ikut dikirim karena Json di AsistenGemini memakai explicitNulls = false.
 *
 * [type] memakai nilai enum Type dari referensi API dalam HURUF BESAR: STRING, NUMBER, INTEGER,
 * BOOLEAN, ARRAY, OBJECT, NULL. (Huruf kecil "object"/"string" adalah gaya JSON Schema untuk field
 * lain, responseJsonSchema; tidak dipakai di sini.)
 */
@Serializable
data class Skema(
    val type: String,
    val properties: Map<String, Skema>? = null,
    val enum: List<String>? = null,
    val required: List<String>? = null,
)

/** Nilai yang BOLEH dipilih model. Dipakai di skema, prompt, dan validasi jawaban. */
val KATEGORI = listOf("AC", "Listrik", "Air", "Bangunan", "Kebersihan", "Lainnya")
val GEDUNG = listOf("GKU 1", "GKU 2", "Labtek 1", "Labtek 3", "Perpustakaan", "Lainnya")
val URGENSI = listOf("Rendah", "Sedang", "Tinggi")

/** Bentuk jawaban yang dipaksakan ke model: satu objek SaranLaporan. */
val SKEMA_SARAN = Skema(
    "OBJECT",
    properties = mapOf(
        "kategori" to Skema("STRING", enum = KATEGORI),
        "gedung" to Skema("STRING", enum = GEDUNG),
        "urgensi" to Skema("STRING", enum = URGENSI),
        "alasan" to Skema("STRING"),
    ),
    required = listOf("kategori", "gedung", "urgensi"),
)

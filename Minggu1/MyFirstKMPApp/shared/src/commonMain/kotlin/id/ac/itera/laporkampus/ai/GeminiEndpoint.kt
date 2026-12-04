package id.ac.itera.laporkampus.ai

/*
 * Dicocokkan dengan dokumentasi Gemini API pada 2026-12-04 (lihat docs/gemini-structured-output.md).
 * - gemini-2.5-flash sudah deprecated (permintaan dialihkan ke model pengganti), jadi dipakai
 *   gemini-3.8-flash: model Flash "Stable" yang tercantum mendukung structured output.
 * - Endpoint REST: POST https://generativelanguage.googleapis.com/v1beta/models/{model}:generateContent
 */

/** Model bawaan AsistenGemini. */
const val MODEL_GEMINI = "gemini-3.8-flash"

const val GEMINI_BASE_URL = "https://generativelanguage.googleapis.com/v1beta"

/** URL generateContent untuk [model]. Kunci API TIDAK dimasukkan ke URL (lihat AsistenGemini). */
fun urlGenerateContent(model: String = MODEL_GEMINI): String = "$GEMINI_BASE_URL/models/$model:generateContent"

# Gemini structured output: kode kita vs dokumentasi

**Tanggal pengecekan:** 4 Desember 2026.

**Halaman yang dibaca:**
- https://ai.google.dev/gemini-api/docs/structured-output dan https://ai.google.dev/gemini-api/docs/models.
  Keduanya sekarang dialihkan (HTTP 301) ke `aistudio.google.com/docs/...`.
- Versi generateContent dari halaman structured output:
  https://aistudio.google.com/docs/structured-output.md?generate-content=true
- Referensi API: https://aistudio.google.com/api-reference/generate-content/generate-content.md
  (bagian `GenerationConfig` dan `Schema`).
- Halaman model: https://aistudio.google.com/docs/models/gemini-3.8-flash.md

| Hal | Di kode kita | Di dokumentasi | Status |
|---|---|---|---|
| Model | `gemini-3.8-flash` (`MODEL_GEMINI` di `ai/GeminiEndpoint.kt`) | `gemini-3.8-flash` berlabel *Stable*; "Structured outputs: supported"; tercantum di tabel *Model support* structured output. `gemini-2.5-flash` **deprecated**: "API requests to gemini-2.5-flash automatically route to its replacement". | **Diganti**: rencana awal `gemini-2.5-flash` menjadi `gemini-3.8-flash` |
| Endpoint | `POST https://generativelanguage.googleapis.com/v1beta/models/{model}:generateContent` | `POST /v1beta/models/{model}:generateContent` | Cocok |
| Kunci API | header `x-goog-api-key` | Contoh REST memakai header `x-goog-api-key` (halaman structured output) atau `?key=` (halaman referensi) | Cocok. Header dipilih supaya kunci tidak ikut tercatat di URL atau log. |
| `responseMimeType` | `generationConfig.responseMimeType = "application/json"` | "application/json: JSON response in the response candidates" | Cocok |
| `responseSchema` | `generationConfig.responseSchema` = objek `Skema` | Dipakai di contoh REST (mode JSON) dan contoh SDK. Halaman structured output yang baru memakai `responseJsonSchema` (gaya JSON Schema). | Cocok, dengan catatan di bawah |
| `type` | `"OBJECT"`, `"STRING"` | Enum `Type` di referensi `Schema`: `TYPE_UNSPECIFIED, STRING, NUMBER, INTEGER, BOOLEAN, ARRAY, OBJECT, NULL` | Cocok (huruf besar) |
| `enum` | `enum` berisi daftar string pada skema `STRING` (`KATEGORI`, `GEDUNG`, `URGENSI`) | "Possible values of the element of Type.STRING with enum format" | Cocok |
| `required` | `required = ["kategori","gedung","urgensi"]` pada skema `OBJECT` (`alasan` opsional) | "Required properties of Type.OBJECT." | Cocok |
| `properties` | `Map<String, Skema>` | "Properties of Type.OBJECT." | Cocok |

## Catatan

- **Dokumentasinya tidak seragam.**
  - Referensi `Schema` (OpenAPI 3.0 subset) memakai tipe huruf besar, dan itulah yang kita kirim lewat
    `responseSchema`.
  - Halaman structured output terbaru menyarankan `responseJsonSchema` (JSON Schema, tipe huruf kecil),
    bahkan bentuk `responseFormat` baru.
  - Di daftar field `GenerationConfig` yang terbaca, `responseSchema` tidak muncul sebagai entri sendiri,
    tetapi masih dipakai di contoh REST dan SDK. Belum dipastikan dengan panggilan sungguhan
    (lihat laporan P9 3.2).
- **Status generateContent:** dokumentasi sekarang menyebut Interactions API sebagai bawaan. generateContent
  disebut "still supported for existing integrations, but is considered a legacy API". Tugas ini tetap
  memakai generateContent sesuai modul.
- **Validasi tetap diperlukan:** walaupun ada `enum`, `AsistenGemini` tetap memeriksa jawaban terhadap
  `KATEGORI`/`GEDUNG`/`URGENSI` sebelum dipakai.

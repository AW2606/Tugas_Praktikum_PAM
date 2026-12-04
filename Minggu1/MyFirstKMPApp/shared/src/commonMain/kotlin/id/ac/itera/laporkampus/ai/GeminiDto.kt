package id.ac.itera.laporkampus.ai

import kotlinx.serialization.Serializable

// DTO untuk REST generateContent Gemini. Nama properti = nama field JSON di dokumentasi.

@Serializable
data class Part(val text: String)

@Serializable
data class Content(val parts: List<Part>)

@Serializable
data class Candidate(val content: Content? = null)

/** Balasan server; candidates bisa kosong/null (misalnya diblokir filter keamanan). */
@Serializable
data class GeminiResponse(val candidates: List<Candidate>? = null)

@Serializable
data class GenerationConfig(
    val responseMimeType: String,
    val responseSchema: Skema,
)

@Serializable
data class GeminiRequest(
    val contents: List<Content>,
    val generationConfig: GenerationConfig,
)

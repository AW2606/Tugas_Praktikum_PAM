package id.ac.itera.laporkampus.data

import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/** Satu-satunya tempat alamat server. my-json-server membaca db.json di root repo ini. */
const val BASE_URL = "https://my-json-server.typicode.com/AW2606/Tugas_Praktikum_PAM"

/**
 * HttpClient bersama. Engine dipilih otomatis per platform dari dependensi:
 * OkHttp (Android), Darwin (iOS), CIO (desktop/JVM).
 */
fun buatClient() = HttpClient {
    install(ContentNegotiation) {
        json(Json { ignoreUnknownKeys = true })
    }
    install(HttpTimeout) {
        requestTimeoutMillis = 10_000
    }
    // Status 4xx/5xx dilempar sebagai exception (ClientRequestException/ServerResponseException).
    expectSuccess = true
}

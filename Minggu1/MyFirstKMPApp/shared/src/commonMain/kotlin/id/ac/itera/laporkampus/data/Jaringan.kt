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
/*
 * PERCOBAAN P6 2.4: ignoreUnknownKeys = false
 *
 * db.json sengaja punya kunci "dibuatPada" yang TIDAK ada di LaporanDto. Dengan
 * ignoreUnknownKeys = false, semua() gagal saat mengubah JSON menjadi List<LaporanDto>:
 *
 *   io.ktor.serialization.JsonConvertException: Illegal input: Unexpected JSON token at offset 103: Encountered an unknown key 'dibuatPada' at path: $[0]
 *   Use 'ignoreUnknownKeys = true' in 'Json {}' builder or '@JsonIgnoreUnknownKeys' annotation to ignore unknown keys.
 *   JSON input: .....petugas":null,"catatan":null,"dibuatPada":"2026-12-01"},{"id.....
 *   ...
 *   Caused by: kotlinx.serialization.json.JsonDecodingException: Unexpected JSON token at offset 103: Encountered an unknown key 'dibuatPada' at path: $[0]
 *
 * Penjelasan: secara bawaan kotlinx.serialization menolak kunci JSON yang tidak punya pasangan
 * properti di kelas tujuan. Ktor membungkus JsonDecodingException itu menjadi JsonConvertException.
 * Dengan ignoreUnknownKeys = true, kunci tambahan dari server dilewati, sehingga aplikasi tidak
 * langsung rusak setiap kali server menambah kolom baru.
 *
 * Catatan: percobaan ini dijalankan dengan Ktor MockEngine yang membalas isi "laporan" dari db.json
 * yang sama, karena my-json-server sedang down (HTTP 530). Error-nya terjadi di sisi klien saat
 * parsing, jadi hasilnya sama dengan memanggil server sungguhan.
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

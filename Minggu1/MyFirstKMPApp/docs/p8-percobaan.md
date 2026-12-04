# P8 1.1 — Percobaan `import android.content.Context` di commonMain

## Langkah

1. Menambahkan sementara satu baris `import android.content.Context` di
   `shared/src/commonMain/kotlin/id/ac/itera/laporkampus/GreetingUtil.kt` (baris 3).
2. Menjalankan `./gradlew :shared:compileKotlinJvm`.
3. Menghapus lagi import tersebut (berkas kembali seperti semula).

## Pesan error persis

```
> Task :shared:compileKotlinJvm FAILED
e: file:///C:/Users/Adhitya%20Warman/Desktop/Pam%20kesekian%20kalinya/Tugas_Praktikum_PAM/Minggu1/MyFirstKMPApp/shared/src/commonMain/kotlin/id/ac/itera/laporkampus/GreetingUtil.kt:3:8 Unresolved reference 'android'.
FAILURE: Build failed with an exception.
BUILD FAILED in 50s
```

## Penjelasan

Kode di `commonMain` **tidak** dikompilasi sekali untuk satu platform, tetapi ikut dikompilasi untuk
**setiap** target proyek ini: Android, desktop (JVM), `iosArm64`, dan `iosSimulatorArm64`. Karena itu
commonMain hanya boleh memakai API yang tersedia di semua target itu (pustaka standar Kotlin, coroutines,
Compose Multiplatform, Ktor, SQLDelight, ...).

`android.content.Context` adalah kelas dari SDK Android. Kelas itu hanya ada di classpath target Android;
di desktop (JVM biasa) dan di iOS (Kotlin/Native) paket `android` sama sekali tidak ada. Maka kompilasi
commonMain untuk target JVM sudah gagal di kata pertama import-nya: `Unresolved reference 'android'`
(kolom 8 = huruf `a` pada `android`). Target iOS akan gagal dengan alasan yang sama.

Jalan keluarnya adalah memisahkan bagian yang khusus platform:

- `expect`/`actual` — misalnya `DriverFactory` (P7): `actual class DriverFactory(context: Context)` ditulis
  di `androidMain`, sedangkan desktop dan iOS punya `actual` sendiri tanpa `Context`.
- **interface** di commonMain dengan implementasi per platform — misalnya `Pemberitahu` (P8 2.2), yang
  implementasinya disuntikkan dari titik masuk (MainActivity, `main()` desktop, MainViewController iOS).

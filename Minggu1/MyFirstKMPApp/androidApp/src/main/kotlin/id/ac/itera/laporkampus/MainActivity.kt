package id.ac.itera.laporkampus

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import id.ac.itera.laporkampus.data.DriverFactory
import id.ac.itera.laporkampus.data.PenyediaDb
import id.ac.itera.laporkampus.platform.PemberitahuAndroid

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        // applicationContext (bukan Activity) supaya database tidak ikut mati saat Activity dibuat ulang.
        PenyediaDb.pasang(DriverFactory(applicationContext))
        val pemberitahu = PemberitahuAndroid(applicationContext)
        // Android 13+ (API 33): notifikasi baru muncul setelah izin POST_NOTIFICATIONS diberikan.
        // Kalau ditolak, aplikasi tetap jalan; PemberitahuAndroid hanya tidak menampilkan apa pun.
        if (Build.VERSION.SDK_INT >= 33) {
            registerForActivityResult(ActivityResultContracts.RequestPermission()) {}
                .launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            // Kunci dari local.properties lewat BuildConfig (lihat androidApp/build.gradle.kts).
            App(pemberitahu, kunciGemini = BuildConfig.GEMINI_API_KEY)
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}

package id.ac.itera.laporkampus.platform

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

/** Android: notifikasi sistem di channel "status". */
class PemberitahuAndroid(private val context: Context) : Pemberitahu {

    init {
        // Channel wajib sejak Android 8 (API 26); membuat ulang channel yang sama tidak berpengaruh.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL, "Status laporan", NotificationManager.IMPORTANCE_DEFAULT)
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    override fun tampilkan(judul: String, isi: String) {
        // Sejak Android 13 (API 33) notifikasi butuh izin POST_NOTIFICATIONS. Tanpa izin: diam saja.
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) return
        val notifikasi = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(judul)
            .setContentText(isi)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(nomor++, notifikasi)
    }

    private companion object {
        const val CHANNEL = "status"
        var nomor = 1
    }
}

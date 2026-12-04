package id.ac.itera.laporkampus.ui

import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination

/**
 * PERCOBAAN P5 2.4: matikan restoreState.
 * Cara mencoba: ubah ke false, jalankan aplikasi, buka tab Asisten, ketik sesuatu di kolom
 * "Tanya asisten", pindah ke Profil, lalu kembali ke Asisten -> kolom KOSONG lagi.
 * Sebabnya: saveState = true tetap MENYIMPAN state tab Asisten saat ditinggalkan, tetapi karena
 * restoreState = false state itu tidak DIPULIHKAN; Asisten dibuat ulang dari awal.
 * Kembalikan ke true setelah selesai mencoba.
 */
const val PAKAI_RESTORE_STATE = true

/**
 * Pindah tab menu bawah dengan benar:
 * - popUpTo(start) { saveState = true }: buang tujuan di atas Beranda dari tumpukan, tapi SIMPAN
 *   state-nya (rememberSaveable, posisi scroll) supaya bisa dipulihkan nanti.
 * - launchSingleTop: klik tab yang sedang aktif tidak menumpuk salinan baru.
 * - restoreState: saat kembali ke tab itu, pulihkan state yang tadi disimpan.
 */
fun pindahTab(nav: NavController, rute: Any) {
    nav.navigate(rute) {
        popUpTo(nav.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = PAKAI_RESTORE_STATE
    }
}

package id.ac.itera.laporkampus.ui

import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination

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
        restoreState = true
    }
}

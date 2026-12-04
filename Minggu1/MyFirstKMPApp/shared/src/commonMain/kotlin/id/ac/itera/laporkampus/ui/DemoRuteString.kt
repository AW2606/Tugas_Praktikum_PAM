package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.savedstate.read

/**
 * PERCOBAAN P5 3.4: rute STRING "detail/{itemId}" dengan argumen Int.
 *
 * - navigate("detail/7")   -> berhasil, tampil "Detail 7".
 * - navigate("detail/abc") -> CRASH saat tombol ditekan. "abc" bukan Int, jadi tidak ada tujuan
 *   yang cocok, dan Navigation melempar (dijalankan di desktop, JVM):
 *
 *   java.lang.IllegalArgumentException: Navigation destination that matches route detail/abc cannot
 *   be found in the navigation graph ComposeNavGraph startDestination={Destination route=awal}
 *       at androidx.navigation.internal.NavControllerImpl.navigate$navigation_runtime(NavControllerImpl.kt:1560)
 *       at androidx.navigation.NavController.navigate(NavController.nonAndroid.kt:373)
 *
 * Bedanya dengan rute bertipe: alamat string baru dicek saat aplikasi BERJALAN, jadi salah ketik
 * atau tipe argumen yang salah baru ketahuan ketika tombolnya ditekan. Dengan rute bertipe,
 * RuteDetail("abc") sudah merah di editor dan gagal compile ("Argument type mismatch: actual type
 * is 'String', but 'Int' was expected"), karena id bertipe Int.
 *
 * Catatan: di Android `it.arguments?.getInt("itemId")` bisa dipakai karena arguments adalah
 * Bundle. Di commonMain arguments bertipe SavedState, jadi dibaca dengan read { getInt(...) }.
 */
@Composable
fun DemoRuteString(kembali: () -> Unit) {
    val navKecil = rememberNavController()
    NavHost(navKecil, startDestination = "awal") {
        composable("awal") {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Demo rute string", fontSize = 24.sp)
                Button(onClick = { navKecil.navigate("detail/7") }) { Text("navigate(\"detail/7\")") }
                Button(onClick = { navKecil.navigate("detail/abc") }) { Text("navigate(\"detail/abc\") (crash)") }
                OutlinedButton(onClick = kembali) { Text("Kembali") }
            }
        }
        composable(
            "detail/{itemId}",
            arguments = listOf(navArgument("itemId") { type = NavType.IntType }),
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Detail ${it.arguments?.read { getInt("itemId") }}", fontSize = 24.sp)
                OutlinedButton(onClick = { navKecil.popBackStack() }) { Text("Kembali") }
            }
        }
    }
}

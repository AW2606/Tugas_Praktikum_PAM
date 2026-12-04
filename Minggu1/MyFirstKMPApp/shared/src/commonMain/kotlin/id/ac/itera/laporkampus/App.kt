package id.ac.itera.laporkampus

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import id.ac.itera.laporkampus.data.PenyediaDb
import id.ac.itera.laporkampus.data.PenyimpananLaporan
import id.ac.itera.laporkampus.data.SumberLaporanOffline
import id.ac.itera.laporkampus.model.belumSelesaiTerbaru
import id.ac.itera.laporkampus.ui.BarisLokasi
import id.ac.itera.laporkampus.ui.DaftarPakaiColumn
import id.ac.itera.laporkampus.ui.DaftarPakaiLazyColumn
import id.ac.itera.laporkampus.ui.DemoRuteString
import id.ac.itera.laporkampus.ui.DetailViewModel
import id.ac.itera.laporkampus.ui.FormLaporan
import id.ac.itera.laporkampus.ui.FormLaporanScreen
import id.ac.itera.laporkampus.ui.FormLaporanTanpaRemember
import id.ac.itera.laporkampus.ui.FormLaporanVariabelBiasa
import id.ac.itera.laporkampus.ui.FormRotasi
import id.ac.itera.laporkampus.ui.FotoLaporan
import id.ac.itera.laporkampus.ui.FotoLaporanTertukar
import id.ac.itera.laporkampus.ui.KartuLaporan
import id.ac.itera.laporkampus.ui.LayarAsisten
import id.ac.itera.laporkampus.ui.DaftarScreen
import id.ac.itera.laporkampus.ui.DaftarViewModel
import id.ac.itera.laporkampus.ui.LayarDaftar
import id.ac.itera.laporkampus.ui.LayarDetail
import id.ac.itera.laporkampus.ui.AsistenViewModel
import id.ac.itera.laporkampus.ui.keRuteForm
import id.ac.itera.laporkampus.ai.AsistenPalsu
import id.ac.itera.laporkampus.ai.AsistenLaporan
import id.ac.itera.laporkampus.di.dataModule
import id.ac.itera.laporkampus.di.uiModule
import org.koin.compose.KoinApplication
import org.koin.compose.koinInject
import org.koin.core.module.Module
import org.koin.dsl.koinConfiguration
import org.koin.dsl.module
import id.ac.itera.laporkampus.ai.AsistenGagal
import id.ac.itera.laporkampus.ui.LayarKesalahan
import id.ac.itera.laporkampus.ui.LayarProfil
import id.ac.itera.laporkampus.ui.RuteAsisten
import id.ac.itera.laporkampus.ui.RuteBeranda
import id.ac.itera.laporkampus.ui.RuteDemoString
import id.ac.itera.laporkampus.ui.RuteDetail
import id.ac.itera.laporkampus.ui.RuteForm
import id.ac.itera.laporkampus.ui.RuteLatihan
import id.ac.itera.laporkampus.ui.RuteProfil
import id.ac.itera.laporkampus.ui.SapaanPelapor
import id.ac.itera.laporkampus.ui.TigaGayaState
import id.ac.itera.laporkampus.ui.TombolAksi
import id.ac.itera.laporkampus.ui.UrutanModifier
import id.ac.itera.laporkampus.ui.contoh
import id.ac.itera.laporkampus.ui.contoh200
import id.ac.itera.laporkampus.ui.jumlahKartuDigambar
import id.ac.itera.laporkampus.ui.pindahTab
import id.ac.itera.laporkampus.ui.tampilkanSapaan
import id.ac.itera.laporkampus.platform.Pemberitahu
import id.ac.itera.laporkampus.platform.PemberitahuPalsu

private val daftarLayar = listOf("Sapaan", "Susunan", "Lokasi", "Foto", "Modifier", "Kartu", "Daftar", "200", "Variabel", "Remember", "Rotasi", "TigaGaya", "Form", "Kesalahan", "MVVM", "Lapor")

/**
 * @param modulPlatform modul Koin kecil dari titik masuk (MainActivity, main() desktop,
 * MainViewController iOS) berisi DriverFactory, Pemberitahu, dan KunciGemini.
 * Bersama dataModule dan uiModule dipasang lewat KoinApplication.
 */
@Composable
@Preview
fun App(modulPlatform: Module = module { single<Pemberitahu> { PemberitahuPalsu() } }) {
    KoinApplication(configuration = koinConfiguration { modules(modulPlatform, dataModule, uiModule) }) {
        MaterialTheme {
            val nav = rememberNavController()
            Scaffold(bottomBar = { MenuBawah(nav) }) { padding ->
                NavigasiUtama(nav, Modifier.padding(padding))
            }
        }
    }
}

/** Satu tab di menu bawah: label, ikon, dan rute bertipe tujuannya. */
private data class TabMenu(val label: String, val ikon: ImageVector, val rute: Any)

private val tabMenu = listOf(
    TabMenu("Beranda", Icons.Default.Home, RuteBeranda),
    TabMenu("Asisten", Icons.Default.Face, RuteAsisten),
    TabMenu("Profil", Icons.Default.Person, RuteProfil),
)

@Composable
private fun MenuBawah(nav: NavHostController) {
    // Tujuan yang sedang tampil; dipakai untuk menandai tab yang aktif.
    val entri by nav.currentBackStackEntryAsState()
    val tujuan = entri?.destination
    NavigationBar {
        tabMenu.forEach { tab ->
            NavigationBarItem(
                selected = tujuan?.hierarchy?.any { it.hasRoute(tab.rute::class) } == true,
                // Dulu (2.2) navigate POLOS: setiap klik menumpuk tujuan baru di back stack dan state
                // tab tidak disimpan. Sekarang pindahTab: tumpukan tetap pendek dan state dipulihkan.
                onClick = { pindahTab(nav, tab.rute) },
                icon = { Icon(tab.ikon, contentDescription = null) },
                label = { Text(tab.label) },
            )
        }
    }
}

/** NavHost menggantikan if/when: setiap layar adalah satu tujuan bertipe dari Rute.kt. */
@Composable
private fun NavigasiUtama(nav: NavHostController, modifier: Modifier = Modifier) {
    // Sementara (P10 3.1): dependensi diambil dari Koin; ViewModel masih dibuat manual (3.2: koinViewModel).
    val pemberitahu = koinInject<Pemberitahu>()
    val asisten = koinInject<AsistenLaporan>()
    NavHost(nav, startDestination = RuteBeranda, modifier = modifier) {
        composable<RuteBeranda> {
            // Offline-first: daftar dibaca dari database (PenyediaDb), server hanya menyegarkan isinya.
            DaftarScreen(
                vm = viewModel { DaftarViewModel(SumberLaporanOffline(PenyediaDb.db)) }, // sementara
                bukaDetail = { nav.navigate(RuteDetail(it.id)) },
                bukaForm = { nav.navigate(RuteForm()) },
                bukaLatihan = { nav.navigate(RuteLatihan) },
                bukaDetailTidakAda = { nav.navigate(RuteDetail(999)) },
                bukaDemoString = { nav.navigate(RuteDemoString) },
            )
        }
        composable<RuteForm> { entry ->
            val awal = entry.toRoute<RuteForm>()
            FormLaporanScreen(awal = awal, selesai = { idBaru ->
                // Buang Form dari tumpukan: Beranda -> Detail, jadi Kembali dari Detail ke Beranda.
                nav.navigate(RuteDetail(idBaru)) {
                    popUpTo<RuteBeranda>()
                    launchSingleTop = true
                }
            })
        }
        composable<RuteDetail> { entry ->
            val id = entry.toRoute<RuteDetail>().id
            // key per id: setiap laporan punya DetailViewModel sendiri.
            val vm = viewModel(key = "detail-$id") { DetailViewModel(id, pemberitahu) }
            val state by vm.uiState.collectAsState()
            LayarDetail(
                state,
                kembali = { nav.popBackStack() },
                tandaiDiproses = vm::tandaiDiproses,
                tandaiSelesai = vm::tandaiSelesai,
            )
        }
        composable<RuteAsisten> {
            val modePalsu = asisten is AsistenPalsu
            // Saklar debug: AsistenGagal untuk menunjukkan keadaan Gagal di emulator/desktop.
            // key berbeda = ViewModel berbeda, jadi mematikan saklar kembali ke asisten biasa.
            var simulasiGagal by rememberSaveable { mutableStateOf(false) }
            val vm = if (simulasiGagal) {
                viewModel(key = "asisten-gagal") { AsistenViewModel(AsistenGagal()) }
            } else {
                viewModel { AsistenViewModel(asisten) }
            }
            // Pakai hanya MENGISI form (tidak mengirim); pelapor tetap menekan Kirim sendiri.
            LayarAsisten(
                vm,
                modePalsu = modePalsu,
                pakai = { deskripsi, saran -> nav.navigate(saran.keRuteForm(deskripsi)) },
                simulasiGagal = simulasiGagal,
                ubahSimulasiGagal = { simulasiGagal = it },
            )
        }
        composable<RuteProfil> { LayarProfil() }
        composable<RuteLatihan> { LayarLatihan() }
        composable<RuteDemoString> { DemoRuteString(kembali = { nav.popBackStack() }) }
    }
}

/**
 * Menu latihan Pertemuan 3-4 (dulu isi App()). Dipertahankan utuh sebagai satu tujuan navigasi
 * (RuteLatihan, tombol "Latihan" di Beranda) supaya semua layar demo lama tetap bisa dibuka.
 */
@Composable
fun LayarLatihan() {
    // rememberSaveable: tab aktif tetap sama setelah layar diputar di Android (lihat tab "Rotasi").
    var layar by rememberSaveable { mutableStateOf(daftarLayar.last()) }
    Column(Modifier.fillMaxSize()) {
        PilihanTombol(daftarLayar, layar) { layar = it }
        HorizontalDivider()
        when (layar) {
            "Sapaan" -> LayarSapaan()
            "Susunan" -> LayarSusunan()
            "Lokasi" -> LayarLokasi()
            "Foto" -> LayarFoto()
            "Modifier" -> UrutanModifier()
            "Kartu" -> LayarKartu()
            "Daftar" -> LayarDaftar(belumSelesaiTerbaru(contoh))
            "200" -> Layar200()
            "Variabel" -> FormLaporanVariabelBiasa()
            "Remember" -> LayarRemember()
            "Rotasi" -> FormRotasi()
            "TigaGaya" -> TigaGayaState()
            "Form" -> FormLaporan()
            "Kesalahan" -> LayarKesalahan()
            "MVVM" -> FormLaporanScreen(selesai = {})
            "Lapor" -> LayarLapor()
        }
    }
}

/** Deretan tombol kecil; yang terpilih memakai Button, sisanya OutlinedButton. */
@Composable
private fun PilihanTombol(pilihan: List<String>, terpilih: String, onPilih: (String) -> Unit) {
    Row(
        Modifier.horizontalScroll(rememberScrollState()).padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        pilihan.forEach { nama ->
            if (nama == terpilih) {
                Button(onClick = { onPilih(nama) }) { Text(nama) }
            } else {
                OutlinedButton(onClick = { onPilih(nama) }) { Text(nama) }
            }
        }
    }
}

@Composable
private fun LayarSapaan() {
    Column(Modifier.padding(16.dp)) {
        SapaanPelapor("Adhitya")
        tampilkanSapaan()
        TombolAksi()
    }
}

@Composable
private fun LayarSusunan() {
    val susunanTersedia = listOf("spacedBy", "SpaceBetween", "Center")
    var nama by remember { mutableStateOf(susunanTersedia.first()) }
    val susunan = when (nama) {
        "SpaceBetween" -> Arrangement.SpaceBetween
        "Center" -> Arrangement.Center
        else -> Arrangement.spacedBy(12.dp)
    }
    Column {
        PilihanTombol(susunanTersedia, nama) { nama = it }
        LayarDaftar(contoh, susunan)
    }
}

@Composable
private fun LayarLokasi() {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BarisLokasi("GKU 1 R201", "5 menit lalu")
        BarisLokasi("Perpustakaan", "1 jam lalu")
        BarisLokasi(
            "Gedung Kuliah Umum 2, lantai 3, ruang 305 dekat tangga darurat sebelah timur",
            "kemarin",
        )
        BarisLokasi("Labtek 1", "baru saja, lebih dari satu baris pun tetap 1/3 lebar")
    }
}

@Composable
private fun LayarFoto() {
    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("FotoLaporan (FotoAtauKosong dulu, lalu LabelStatus):")
        FotoLaporan(contoh[1])
        Text("FotoLaporanTertukar (LabelStatus dulu, lalu FotoAtauKosong):")
        FotoLaporanTertukar(contoh[1])
    }
}

@Composable
private fun LayarKartu() {
    val laporan = contoh[1]
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Default:")
        KartuLaporan(laporan)
        Text("ringkas = true:")
        KartuLaporan(laporan, ringkas = true)
        Text("onKlik (klik lalu lihat konsol):")
        KartuLaporan(laporan, onKlik = { println("Buka detail ${laporan.id}") })
    }
}

@Composable
private fun Layar200() {
    val versi = listOf("Column", "LazyColumn")
    var pilihan by remember { mutableStateOf(versi.first()) }
    Column {
        PilihanTombol(versi, pilihan) {
            // Reset penghitung supaya angka di konsol hanya milik versi yang baru dipilih.
            jumlahKartuDigambar = 0
            println("=== Pindah ke $it ===")
            pilihan = it
        }
        when (pilihan) {
            "Column" -> DaftarPakaiColumn(contoh200)
            else -> DaftarPakaiLazyColumn(contoh200)
        }
    }
}

@Composable
private fun LayarRemember() {
    Column {
        Text("Dengan remember:", Modifier.padding(start = 16.dp, top = 16.dp))
        FormLaporan()
        Text("Tanpa remember:", Modifier.padding(start = 16.dp, top = 16.dp))
        FormLaporanTanpaRemember()
    }
}

/** Layar "Lapor": menukar antara form (MVVM) dan daftar yang membaca PenyimpananLaporan. */
@Composable
private fun LayarLapor() {
    var diForm by remember { mutableStateOf(false) }
    val daftar by PenyimpananLaporan.daftar.collectAsState()
    Column {
        Button(onClick = { diForm = !diForm }, modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(if (diForm) "Lihat daftar" else "Lapor")
        }
        if (diForm) {
            FormLaporanScreen(selesai = {})
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(daftar, key = { it.id }) { KartuLaporan(it) }
            }
        }
    }
}

package id.ac.itera.laporkampus.di

import id.ac.itera.laporkampus.ai.AsistenGemini
import id.ac.itera.laporkampus.ai.AsistenLaporan
import id.ac.itera.laporkampus.ai.AsistenPalsu
import id.ac.itera.laporkampus.ai.KunciGemini
import id.ac.itera.laporkampus.data.LaporanApi
import id.ac.itera.laporkampus.data.PenyediaDb
import id.ac.itera.laporkampus.data.PenyimpanDraf
import id.ac.itera.laporkampus.data.PenyimpanDrafDb
import id.ac.itera.laporkampus.data.Sumber
import id.ac.itera.laporkampus.data.SumberLaporanJaringan
import id.ac.itera.laporkampus.data.SumberLaporanOffline
import id.ac.itera.laporkampus.data.buatClient
import id.ac.itera.laporkampus.db.LaporKampusDb
import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.ui.AsistenViewModel
import id.ac.itera.laporkampus.ui.DaftarViewModel
import id.ac.itera.laporkampus.ui.DetailViewModel
import id.ac.itera.laporkampus.ui.FormLaporanViewModel
import id.ac.itera.laporkampus.ui.RuteForm
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/*
 * Susunan DI aplikasi:
 * - modul PLATFORM: dibuat di titik masuk (MainActivity / main() desktop / MainViewController iOS),
 *   menyediakan hal yang berbeda per platform: DriverFactory, Pemberitahu, KunciGemini.
 * - dataModule: sumber data bersama (HTTP client, API, database, Sumber, draf, asisten AI).
 * - uiModule: ViewModel setiap layar.
 * App() memasang ketiganya dengan KoinApplication.
 */

val dataModule = module {
    single { buatClient() }
    single { LaporanApi(get()) }
    // Sementara (P10 3.1) memakai database dari PenyediaDb, yang dipasang oleh titik masuk.
    single<LaporKampusDb> { PenyediaDb.db }
    single<Sumber<Laporan>> { SumberLaporanJaringan(get()) }
    single { SumberLaporanOffline(get(), get()) }
    single<PenyimpanDraf> { PenyimpanDrafDb(get<LaporKampusDb>().drafQueries) }
    // Kunci tersedia -> Gemini; kosong/tidak disediakan -> AsistenPalsu ("mode palsu").
    single<AsistenLaporan> {
        val kunci = getOrNull<KunciGemini>()
        if (kunci == null || kunci.kosong) AsistenPalsu() else AsistenGemini(get(), kunci.nilai)
    }
}

val uiModule = module {
    viewModelOf(::DaftarViewModel)
    // Bukan viewModelOf: parameter `awal` (isian dari Asisten) tidak ada di graf Koin, jadi
    // dioper lewat parametersOf(rute); tanpa parameter = form kosong.
    viewModel { params -> FormLaporanViewModel(get(), get(), params.getOrNull<RuteForm>() ?: RuteForm()) }
    viewModel { (id: Int) -> DetailViewModel(id, get()) }
    viewModelOf(::AsistenViewModel)
}

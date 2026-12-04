package id.ac.itera.laporkampus.di

import androidx.lifecycle.viewModelScope
import id.ac.itera.laporkampus.ai.AsistenLaporan
import id.ac.itera.laporkampus.ai.AsistenPalsu
import id.ac.itera.laporkampus.ai.KunciGemini
import id.ac.itera.laporkampus.ai.SaranLaporan
import id.ac.itera.laporkampus.apiUji
import id.ac.itera.laporkampus.data.DrafPalsu
import id.ac.itera.laporkampus.data.DriverFactory
import id.ac.itera.laporkampus.data.LaporanApi
import id.ac.itera.laporkampus.data.PenyimpanDraf
import id.ac.itera.laporkampus.data.Sumber
import id.ac.itera.laporkampus.data.SumberLaporanFake
import id.ac.itera.laporkampus.data.SumberLaporanOffline
import id.ac.itera.laporkampus.db.LaporKampusDb
import id.ac.itera.laporkampus.dbUji
import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.platform.Pemberitahu
import id.ac.itera.laporkampus.platform.PemberitahuPalsu
import id.ac.itera.laporkampus.ui.AsistenUiState
import id.ac.itera.laporkampus.ui.AsistenViewModel
import id.ac.itera.laporkampus.ui.DaftarViewModel
import id.ac.itera.laporkampus.ui.DetailViewModel
import id.ac.itera.laporkampus.ui.FormLaporanViewModel
import id.ac.itera.laporkampus.ui.RuteForm
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module
import org.koin.test.KoinTest
import org.koin.test.get
import org.koin.test.verify.definition
import org.koin.test.verify.injectedParameters
import org.koin.test.verify.verify
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertSame

/**
 * Di jvmTest (bukan commonTest) karena:
 * - DaftarViewModel butuh SumberLaporanOffline -> LaporKampusDb; database uji memakai driver SQLite
 *   JVM in-memory (dbUji()), yang tidak ada di commonTest;
 * - Module.verify() dari koin-test hanya tersedia di JVM.
 */
@OptIn(ExperimentalCoroutinesApi::class, KoinExperimentalAPI::class)
class ModulAplikasiTest : KoinTest {

    /** Semua yang dibutuhkan uiModule, diganti fake/in-memory. */
    private val modulUji = module {
        single<Sumber<Laporan>> { SumberLaporanFake() }
        single<AsistenLaporan> { AsistenPalsu() }
        single<PenyimpanDraf> { DrafPalsu() }
        single<Pemberitahu> { PemberitahuPalsu() }
        single { SumberLaporanOffline(dbUji(), apiUji(null)) }
    }

    @BeforeTest fun mulai() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        startKoin { modules(modulUji, uiModule) }
    }

    @AfterTest fun tutup() {
        stopKoin()
        Dispatchers.resetMain()
    }

    @Test
    fun formLaporanViewModelMemakaiSumberFake() = runTest {
        val vm = get<FormLaporanViewModel>()
        assertNotNull(vm)
        vm.ubahJudul("AC mati")
        vm.ubahLokasi("GKU 1")
        vm.kirim()
        advanceUntilIdle()
        val fake = get<Sumber<Laporan>>()
        assertIs<SumberLaporanFake>(fake)
        assertEquals(1, fake.jumlahKirim, "kirim() lewat ViewModel sampai ke fake yang sama (single)")
        vm.viewModelScope.cancel()
    }

    @Test
    fun formDenganParameterAwal() {
        val vm = get<FormLaporanViewModel> { parametersOf(RuteForm("AC: netes", "GKU 1", 5)) }
        assertEquals("AC: netes", vm.uiState.value.judul)
        vm.viewModelScope.cancel()
    }

    @Test
    fun asistenViewModelMemakaiAsistenPalsu() = runTest {
        assertIs<AsistenPalsu>(get<AsistenLaporan>())
        val vm = get<AsistenViewModel>()
        vm.minta("AC netes")
        advanceUntilIdle()
        assertEquals(AsistenUiState.Saran(SaranLaporan("AC", "GKU 1", "Sedang", "data palsu")), vm.ui.value)
        vm.viewModelScope.cancel()
    }

    @Test
    fun detailDanDaftarBisaDibuat() {
        val detail = get<DetailViewModel> { parametersOf(7) }
        val daftar = get<DaftarViewModel>()
        assertNotNull(detail)
        assertNotNull(daftar)
        detail.viewModelScope.cancel()
        daftar.viewModelScope.cancel()
    }

    @Test
    fun setiapPermintaanViewModelBaruTetapiSumberSama() {
        val a = get<AsistenViewModel>()
        val b = get<AsistenViewModel>()
        assert(a !== b) { "viewModel { } = factory: objek baru setiap kali diminta" }
        assertSame(get<Sumber<Laporan>>(), get<Sumber<Laporan>>(), "single = satu objek")
        a.viewModelScope.cancel(); b.viewModelScope.cancel()
    }

    /**
     * verify(): memeriksa (tanpa menjalankan) bahwa setiap parameter konstruktor punya definisi.
     * Hal yang memang datang dari LUAR modul didaftarkan sebagai extraTypes: modul platform
     * (DriverFactory, Pemberitahu, KunciGemini) dan parameter konstruktor HttpClient.
     * Parameter yang dioper lewat parametersOf didaftarkan dengan injectedParameters.
     */
    @Test
    fun modulAplikasiLengkap() {
        module { includes(dataModule, uiModule) }.verify(
            extraTypes = listOf(
                DriverFactory::class, Pemberitahu::class, KunciGemini::class,
                HttpClientEngine::class, HttpClientConfig::class,
            ),
            injections = injectedParameters(
                definition<DetailViewModel>(Int::class),
                definition<FormLaporanViewModel>(RuteForm::class),
            ),
        )
    }

    @Test
    fun modulUjiLengkap() {
        module { includes(modulUji, uiModule) }.verify(
            extraTypes = listOf(LaporKampusDb::class, LaporanApi::class),
            injections = injectedParameters(
                definition<DetailViewModel>(Int::class),
                definition<FormLaporanViewModel>(RuteForm::class),
            ),
        )
    }
}

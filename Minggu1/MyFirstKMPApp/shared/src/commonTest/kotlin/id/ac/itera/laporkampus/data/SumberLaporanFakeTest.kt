package id.ac.itera.laporkampus.data

import id.ac.itera.laporkampus.model.Laporan
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class SumberLaporanFakeTest {
    @Test
    fun kirimMenambahIsiDanMemberiIdBaru() = runTest {
        val fake = SumberLaporanFake()
        val baru = fake.kirim(Laporan(0, "Pintu macet", "GKU 1", null))
        assertEquals(104, baru.id)
        assertEquals(4, fake.semua().size)
        assertEquals("Pintu macet", fake.pantau(104).first().judul)
        assertEquals(1, fake.jumlahKirim)
    }

    @Test
    fun gagalDilemparOlehSetiapFungsi() = runTest {
        val fake = SumberLaporanFake(gagal = IllegalStateException("server mati"))
        assertFailsWith<IllegalStateException> { fake.semua() }
        assertFailsWith<IllegalStateException> { fake.ambil(101) }
        assertFailsWith<IllegalStateException> { fake.pantau(101).first() }
        assertFailsWith<IllegalStateException> { fake.kirim(Laporan(0, "x", "y", null)) }
        assertEquals(1, fake.jumlahKirim, "percobaan kirim yang gagal tetap dihitung")
        assertEquals(3, fake.isi.size, "isi tidak berubah saat gagal")
    }
}

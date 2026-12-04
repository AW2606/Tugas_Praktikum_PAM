package id.ac.itera.laporkampus

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import id.ac.itera.laporkampus.db.LaporKampusDb
import kotlin.test.Test
import kotlin.test.assertEquals

class LaporanQueriesTest {

    @Test
    fun simpanDuaKaliLaluExecuteAsList() {
        // Database di memori: hilang setelah test selesai, tidak menyentuh berkas apa pun.
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        LaporKampusDb.Schema.create(driver)
        val q = LaporKampusDb(driver).laporanQueries

        q.simpan(7, "AC mati", "GKU 1 R201", "Diproses", "Pak Joko", null)
        q.simpan(8, "Kursi patah", "GKU 2 R305", "Baru", null, null)

        println(q.semua().executeAsList())
        println(q.byId(7).executeAsOneOrNull())

        assertEquals(listOf(8L, 7L), q.semua().executeAsList().map { it.id }, "ORDER BY id DESC")
        assertEquals("Pak Joko", q.byId(7).executeAsOneOrNull()?.petugas)
        driver.close()
    }
}

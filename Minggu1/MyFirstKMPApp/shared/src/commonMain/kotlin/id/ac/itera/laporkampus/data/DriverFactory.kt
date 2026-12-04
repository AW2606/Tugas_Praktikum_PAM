package id.ac.itera.laporkampus.data

import app.cash.sqldelight.db.SqlDriver

/** Pembuat SqlDriver per platform (Android butuh Context, desktop/iOS tidak). */
expect class DriverFactory {
    fun createDriver(): SqlDriver
}

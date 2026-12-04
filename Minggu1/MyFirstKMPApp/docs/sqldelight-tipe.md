# Tipe kolom SQL dan kelas buatan SQLDelight

Sumber: `shared/src/commonMain/sqldelight/id/ac/itera/laporkampus/db/Laporan.sq`.
Kelas buatan dibaca dari
`shared/build/generated/sqldelight/code/LaporKampusDb/commonMain/id/ac/itera/laporkampus/db/`
(`LaporanEntity.kt` dan `LaporanQueries.kt`, SQLDelight 2.4.1). Berkas buatan ini tidak disimpan di git;
dibuat ulang oleh task `:shared:generateCommonMainLaporKampusDbInterface`.

## Tabel tipe kolom

| Kolom SQL | Tipe SQL | Properti Kotlin buatan | Tipe Kotlin |
|---|---|---|---|
| `id` | `INTEGER NOT NULL PRIMARY KEY` | `id` | `Long` (di parameter `simpan`: `Long?`) |
| `judul` | `TEXT NOT NULL` | `judul` | `String` |
| `lokasi` | `TEXT NOT NULL` | `lokasi` | `String` |
| `status` | `TEXT NOT NULL` | `status` | `String` |
| `petugas` | `TEXT` | `petugas` | `String?` |
| `catatan` | `TEXT` | `catatan` | `String?` |

## Potongan asli kelas buatan

`LaporanEntity.kt`:

```kotlin
public data class LaporanEntity(
  public val id: Long,
  public val judul: String,
  public val lokasi: String,
  public val status: String,
  public val petugas: String?,
  public val catatan: String?,
)
```

Tanda tangan fungsi di `LaporanQueries.kt`:

```kotlin
public fun semua(): Query<LaporanEntity> = semua(::LaporanEntity)

public fun byId(id: Long): Query<LaporanEntity> = byId(id, ::LaporanEntity)

public fun simpan(
  id: Long?,
  judul: String,
  lokasi: String,
  status: String,
  petugas: String?,
  catatan: String?,
): QueryResult<Long>
```

(Ada juga versi generik `semua(mapper)` dan `byId(id, mapper)` yang menerima lambda untuk memetakan
setiap baris ke tipe lain, serta `hapusSemua(): QueryResult<Long>`.)

## Kenapa `id` menjadi `Long`?

SQLite hanya punya satu tipe bilangan bulat, `INTEGER`, yang menyimpan nilai bertanda hingga **8 byte
(64 bit)**. Supaya tidak ada nilai yang terpotong, SQLDelight selalu memetakan `INTEGER` ke `Long`
(64 bit) dan bukan `Int` (32 bit). Karena model aplikasi memakai `id: Int`, saat menyimpan dipakai
`id.toLong()` dan saat membaca `id.toInt()`.

Di parameter `simpan`, `id` bertipe **`Long?`**: kolom `INTEGER PRIMARY KEY` di SQLite adalah alias
`rowid`, sehingga `INSERT` boleh mengisi `NULL` dan SQLite akan memberi id baru secara otomatis.
Saat **membaca** (`LaporanEntity.id`), nilainya selalu ada, jadi tipenya `Long` biasa.

## Kenapa `petugas` menjadi `String?`?

Kolom `petugas` (dan `catatan`) dideklarasikan `TEXT` **tanpa** `NOT NULL`, artinya boleh berisi `NULL`
di database. SQLDelight membawa informasi itu ke Kotlin sebagai tipe nullable `String?`, sehingga
compiler memaksa kita menangani kemungkinan kosong (misalnya `petugas.orEmpty()`). Kolom yang `NOT NULL`
(`judul`, `lokasi`, `status`) menjadi `String` biasa. Di kode buatan terlihat bedanya:
`cursor.getString(1)!!` untuk `judul`, tetapi `cursor.getString(4)` tanpa `!!` untuk `petugas`.

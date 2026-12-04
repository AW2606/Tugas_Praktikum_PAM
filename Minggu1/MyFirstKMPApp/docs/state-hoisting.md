# State turun, event naik: FormLaporan

`FormLaporan` (`shared/src/commonMain/kotlin/id/ac/itera/laporkampus/ui/FormLaporan.kt`) adalah
**satu-satunya pemilik state** `judul`, `lokasi`, dan `deskripsi`. Tiga `KolomTeks` tidak punya state
sendiri (stateless): mereka hanya menampilkan nilai yang diturunkan dan melaporkan ketikan ke atas.

## Diagram (Mermaid)

```mermaid
flowchart TD
    F["FormLaporan<br/>(pemilik state: judul, lokasi, deskripsi)"]
    KJ["KolomTeks 'Judul'"]
    KL["KolomTeks 'Lokasi'"]
    KD["KolomTeks 'Deskripsi'"]
    B["Button 'Kosongkan'"]
    P["Text pratinjau<br/>&quot;$judul di $lokasi&quot;"]

    F -- "value = judul (turun)" --> KJ
    F -- "value = lokasi (turun)" --> KL
    F -- "value = deskripsi (turun)" --> KD
    KJ -. "onValueChange(teksBaru) (naik)" .-> F
    KL -. "onValueChange(teksBaru) (naik)" .-> F
    KD -. "onValueChange(teksBaru) (naik)" .-> F
    B -. "onClick: judul = lokasi = deskripsi = &quot;&quot; (naik)" .-> F
    F -- "judul, lokasi (turun)" --> P
```

Garis tegas = **state turun** (nilai). Garis putus-putus = **event naik** (lambda).

## Diagram (teks/ASCII)

```
                 +------------------------------------------------+
                 |                  FormLaporan                   |
                 |   pemilik state: judul, lokasi, deskripsi      |
                 +------------------------------------------------+
                    |  ^          |  ^          |  ^       ^      |
       value=judul  |  |          |  |          |  |       |      | judul, lokasi
          (turun)   v  |          v  |          v  |       |      v   (turun)
              +-----------+ +-----------+ +-------------+  |  +-------------------+
              | KolomTeks | | KolomTeks | |  KolomTeks  |  |  |   Text pratinjau  |
              |  "Judul"  | | "Lokasi"  | | "Deskripsi" |  |  | "$judul di $lokasi"|
              +-----------+ +-----------+ +-------------+  |  +-------------------+
                    |             |              |         |
                    +-------------+--------------+         |
                    onValueChange(teksBaru)  (naik)        |
                                                           |
                                    +-------------------+  |
                                    | Button Kosongkan  |--+  onClick (naik):
                                    +-------------------+     judul = lokasi = deskripsi = ""
```

## Alurnya

1. `FormLaporan` menyimpan `var judul by remember { mutableStateOf("") }` (begitu juga `lokasi`, `deskripsi`).
2. **State turun:** nilai diberikan ke setiap `KolomTeks` lewat parameter `value`, dan ke `Text` pratinjau.
3. **Event naik:** saat pengguna mengetik, `KolomTeks` memanggil `onValueChange(teksBaru)`; lambda milik
   `FormLaporan` (`{ judul = it }`) yang benar-benar mengubah state.
4. Tombol **Kosongkan** juga hanya mengirim event (`onClick`) ke `FormLaporan`, yang mengosongkan ketiga state.
5. Perubahan state memicu recomposition, sehingga kolom dan pratinjau selalu menampilkan nilai yang sama:
   hanya ada **satu sumber kebenaran**.

Bandingkan dengan `KolomTeksSalah` di `ui/KesalahanUmum.kt` (tab "Kesalahan"): kolom itu menyimpan salinan
`isi` sendiri, sehingga setelah Kosongkan pratinjau kosong tetapi kolom masih berisi teks lama.

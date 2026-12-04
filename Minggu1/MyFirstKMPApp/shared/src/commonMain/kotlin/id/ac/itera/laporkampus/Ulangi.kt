package id.ac.itera.laporkampus

/** Higher-order function: menjalankan [aksi] sebanyak [kali], memberi nomor putaran 1..kali. */
fun ulangi(kali: Int, aksi: (Int) -> Unit) {
    for (i in 1..kali) aksi(i)
}

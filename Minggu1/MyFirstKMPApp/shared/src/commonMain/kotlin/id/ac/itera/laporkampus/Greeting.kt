package id.ac.itera.laporkampus

class Greeting {
    // getPlatform() dideklarasikan dengan expect di commonMain,
    // isinya (actual) ditulis terpisah di androidMain, iosMain, dan jvmMain.
    private val platform = getPlatform()

    fun greet(): String =
        sayHello(NAMA) + "\nNIM: $NIM\nPlatform: ${platform.name}"
}

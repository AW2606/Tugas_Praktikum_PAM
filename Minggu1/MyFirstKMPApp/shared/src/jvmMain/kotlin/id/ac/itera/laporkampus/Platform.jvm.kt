package id.ac.itera.laporkampus

class JVMPlatform: Platform {
    override val name: String = "Desktop JVM (Java ${System.getProperty("java.version")})"
}

actual fun getPlatform(): Platform = JVMPlatform()

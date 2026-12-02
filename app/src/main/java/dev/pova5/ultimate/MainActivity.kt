package dev.pova5.ultimate

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.documentfile.provider.DocumentFile

class MainActivity : ComponentActivity() {
    private lateinit var status: TextView

    private val folderPicker = registerForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri: Uri? ->
        if (uri == null) {
            status.text = "Folder selection cancelled."
            return@registerForActivityResult
        }
        try {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            contentResolver.takePersistableUriPermission(uri, flags)
            createProfile(uri)
        } catch (e: Exception) {
            status.text = "Storage permission error: ${e.message ?: "unknown error"}"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 48, 40, 40)
            gravity = Gravity.CENTER_HORIZONTAL
        }
        val title = TextView(this).apply {
            text = "POVA5 Ultimate"
            textSize = 26f
        }
        val details = TextView(this).apply {
            text = "Device: ${Build.MANUFACTURER} ${Build.MODEL}\nAndroid: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})\nTarget: Minecraft 1.20.1 • Forge 47.4.29 • Java 17 ARM64\n\nCreates a separate profile template in a folder you select. Existing worlds and mods are not changed."
            textSize = 15f
            setPadding(0, 24, 0, 24)
        }
        val choose = Button(this).apply {
            text = "Choose Zalith folder"
            setOnClickListener { folderPicker.launch(null) }
        }
        status = TextView(this).apply {
            text = "Ready. Select the intended Zalith game directory."
            textSize = 14f
            setPadding(0, 24, 0, 0)
        }
        layout.addView(title)
        layout.addView(details)
        layout.addView(choose)
        layout.addView(status)
        setContentView(layout)
    }

    private fun createProfile(treeUri: Uri) {
        val root = DocumentFile.fromTreeUri(this, treeUri)
        if (root == null || !root.canWrite()) {
            status.text = "Selected folder is not writable. Choose a writable Zalith directory."
            return
        }
        val folder = root.findFile("POVA5-Ultimate-profile")
            ?: root.createDirectory("POVA5-Ultimate-profile")
        if (folder == null) {
            status.text = "Could not create profile directory."
            return
        }

        val profile = """
            POVA5 Ultimate — profile template
            Device detected: ${Build.MANUFACTURER} ${Build.MODEL}
            Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})
            Target device: TECNO POVA 5 / MediaTek Helio G99 / Mali-G57 MC2
            Minecraft: 1.20.1
            Forge: 47.4.29
            Java: 17 ARM64 (select the runtime inside Zalith)

            HEAP STARTING POINT
            Initial test: 3072 MiB maximum heap.
            Optional comparison: 3584 MiB only if the device remains stable and Android has sufficient free memory.
            Memory Fusion is storage-backed virtual memory; it is not equivalent to physical RAM.

            JVM ARGUMENTS (add only if supported by your Zalith version)
            -XX:+UseG1GC
            -XX:MaxGCPauseMillis=100
            -XX:+ParallelRefProcEnabled
            -Dfile.encoding=UTF-8

            GAME SETTINGS STARTING POINT
            Render distance: 6 chunks
            Simulation distance: 4 chunks
            FPS limit: 60
            Reduce shader/resource-pack load before changing heap size.

            RENDERER NOTES
            Test only renderer builds explicitly compatible with your Zalith version and device.
            MobileGlues can be a first test candidate; GL4ES and Zink are alternatives only when supported.
            Keep a known-working renderer as fallback. This template does not download or install renderer binaries.

            INSTALLATION
            Install Forge through Zalith's supported installer flow.
            This tool does not modify existing worlds, mods, Forge libraries, or launcher-private files.
            It only writes these notes into the new POVA5-Ultimate-profile folder.
        """.trimIndent()

        val diagnostics = """
            POVA5 Ultimate diagnostics
            Manufacturer: ${Build.MANUFACTURER}
            Model: ${Build.MODEL}
            Device: ${Build.DEVICE}
            Product: ${Build.PRODUCT}
            Android release: ${Build.VERSION.RELEASE}
            SDK: ${Build.VERSION.SDK_INT}
            Supported ABIs: ${Build.SUPPORTED_ABIS.joinToString()}
            Runtime recommendation: use the Java 17 ARM64 runtime configured in Zalith.
            Note: this basic report does not read thermal sensors or change device performance policies.
        """.trimIndent()

        val okProfile = writeText(folder, "PROFILE-README.txt", profile)
        val okDiagnostics = writeText(folder, "DEVICE-DIAGNOSTICS.txt", diagnostics)
        status.text = if (okProfile && okDiagnostics) {
            "Profile template and diagnostics created. Existing worlds and mods were not touched."
        } else {
            "Folder created, but one or more files could not be written. Check folder permissions."
        }
        Toast.makeText(this, status.text, Toast.LENGTH_LONG).show()
    }

    private fun writeText(folder: DocumentFile, name: String, text: String): Boolean {
        return try {
            val file = folder.findFile(name) ?: folder.createFile("text/plain", name)
            if (file == null) return false
            contentResolver.openOutputStream(file.uri, "wt")?.bufferedWriter()?.use { it.write(text) }
                ?: return false
            true
        } catch (_: Exception) {
            false
        }
    }
}

package dev.pova5.ultimate

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.DocumentsContract
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.documentfile.provider.DocumentFile

class MainActivity : Activity() {
    private lateinit var status: TextView

    private val folderPicker = registerForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri: Uri? ->
        if (uri == null) {
            status.text = "No folder selected."
            return@registerForActivityResult
        }
        val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        contentResolver.takePersistableUriPermission(uri, flags)
        createProfile(uri)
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
        val description = TextView(this).apply {
            text = "Zalith 2.9 • Minecraft 1.20.1 • Forge 47.4.29\nCreates a separate template in a folder you choose. It does not modify existing worlds or mods."
            textSize = 16f
            setPadding(0, 24, 0, 24)
        }
        val choose = Button(this).apply {
            text = "Choose Zalith folder"
            setOnClickListener { folderPicker.launch(null) }
        }
        status = TextView(this).apply {
            text = "Ready. Select the intended game/profile directory."
            textSize = 14f
            setPadding(0, 24, 0, 0)
        }
        layout.addView(title)
        layout.addView(description)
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
        val readme = """
            POVA5 Ultimate profile template
            Device target: TECNO POVA 5 / Helio G99 / Mali-G57 MC2
            Minecraft: 1.20.1
            Forge: 47.4.29
            Java: 17 ARM64 (select the runtime inside Zalith)

            Suggested starting heap: 3072 MiB.
            Optional test: 3584 MiB only if Android retains enough free memory and the game remains stable.
            JVM starting arguments:
            -XX:+UseG1GC
            -XX:MaxGCPauseMillis=100
            -XX:+ParallelRefProcEnabled
            -Dfile.encoding=UTF-8

            These are starting recommendations, not guaranteed FPS improvements.
            Install Forge using Zalith's own supported installer. Do not copy this folder over an existing game directory.
            Renderer: test a compatible MobileGlues build first; keep the currently working renderer as fallback.
            GL4ES and Zink are alternatives only when supported by the launcher/device build.
            This tool does not install renderer binaries or modify existing worlds/mods.
        """.trimIndent()
        val existing = folder.findFile("PROFILE-README.txt")
        val file = existing ?: folder.createFile("text/plain", "PROFILE-README.txt")
        if (file == null) {
            status.text = "Directory created, but profile note could not be written."
            return
        }
        contentResolver.openOutputStream(file.uri, "wt")?.bufferedWriter()?.use { it.write(readme) }
        status.text = "Created POVA5-Ultimate-profile safely. Existing worlds and mods were not touched."
        Toast.makeText(this, "Profile template created", Toast.LENGTH_LONG).show()
    }
}

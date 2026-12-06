package com.xtremetv.android

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import org.json.JSONArray

private data class TvChannel(val name: String, val url: String, val category: String)

class MainActivity : Activity() {
    private var player: ExoPlayer? = null
    private lateinit var playerView: PlayerView
    private lateinit var channelList: LinearLayout
    private lateinit var status: TextView
    private val channels = mutableListOf<TvChannel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildInterface()
        player = ExoPlayer.Builder(this).build()
        playerView.player = player
        status.text = "Importá un archivo TB.json con enlaces que tengas autorización para reproducir."
    }

    private fun buildInterface() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(8, 13, 24))
            setPadding(22, 18, 22, 18)
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val title = TextView(this).apply {
            text = "XTREME TV"
            textSize = 25f
            setTextColor(Color.WHITE)
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        header.addView(title, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        val importButton = Button(this).apply {
            text = "IMPORTAR TB.JSON"
            setOnClickListener {
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "*/*"
                }
                startActivityForResult(intent, 1001)
            }
        }
        header.addView(importButton)
        root.addView(header)

        status = TextView(this).apply {
            textSize = 14f
            setTextColor(Color.LTGRAY)
            setPadding(4, 10, 4, 10)
        }
        root.addView(status)

        val body = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val scroll = ScrollView(this)
        channelList = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(channelList)
        body.addView(scroll, LinearLayout.LayoutParams(0, 0, 0.38f).apply { height = 0; weight = 0.38f })

        playerView = PlayerView(this).apply {
            useController = true
            setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING)
            setBackgroundColor(Color.BLACK)
        }
        body.addView(playerView, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 0.62f))
        root.addView(body, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(root)
    }


    @Deprecated("Deprecated by Android, retained for compatibility with the minimum SDK")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1001 && resultCode == RESULT_OK) {
            data?.data?.let { loadJson(it) }
        }
    }

    private fun loadJson(uri: Uri) {
        try {
            val text = contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                ?: throw IllegalArgumentException("No se pudo leer el archivo")
            val categories = JSONArray(text)
            channels.clear()
            for (i in 0 until categories.length()) {
                val categoryObject = categories.optJSONObject(i) ?: continue
                val category = categoryObject.optString("name", "Canales")
                if (category.contains("ADULTOS", ignoreCase = true)) continue
                val list = categoryObject.optJSONArray("lista") ?: continue
                for (j in 0 until list.length()) {
                    val item = list.optJSONObject(j) ?: continue
                    // No se importan entradas que declaren DRM; la app no extrae ni evita licencias.
                    if (item.has("drm_license_url")) continue
                    val name = item.optString("name", "Canal")
                    val url = item.optString("uri", "")
                    if ((url.startsWith("https://") || url.startsWith("http://")) &&
                        (url.contains(".m3u8", true) || url.contains(".mpd", true) || url.contains(".ts", true))) {
                        channels.add(TvChannel(name, url, category))
                    }
                }
            }
            renderChannels()
            status.text = "Canales importados: ${channels.size}. Solo se muestran entradas sin campo DRM."
            if (channels.isEmpty()) Toast.makeText(this, "No se encontraron enlaces compatibles sin DRM declarado.", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "No se pudo importar el JSON: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun renderChannels() {
        channelList.removeAllViews()
        var lastCategory = ""
        channels.forEach { channel ->
            if (channel.category != lastCategory) {
                lastCategory = channel.category
                val heading = TextView(this).apply {
                    text = lastCategory
                    textSize = 16f
                    setTextColor(Color.rgb(85, 199, 255))
                    setPadding(8, 12, 8, 5)
                }
                channelList.addView(heading)
            }
            val button = Button(this).apply {
                text = channel.name
                isAllCaps = false
                textSize = 13f
                setOnClickListener { play(channel) }
            }
            channelList.addView(button, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        }
    }

    private fun play(channel: TvChannel) {
        try {
            val item = MediaItem.fromUri(channel.url)
            player?.setMediaItem(item)
            player?.prepare()
            player?.playWhenReady = true
            status.text = "Reproduciendo: ${channel.name}"
        } catch (e: Exception) {
            Toast.makeText(this, "No se pudo iniciar el canal.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onStop() {
        super.onStop()
        player?.pause()
    }

    override fun onDestroy() {
        playerView.player = null
        player?.release()
        player = null
        super.onDestroy()
    }
}

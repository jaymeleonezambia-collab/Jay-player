package com.royalhouse.royalmediaplayer

import android.app.Activity
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

class MainActivity : Activity() {

    private lateinit var player: ExoPlayer
    private lateinit var playerView: PlayerView
    private lateinit var listBox: LinearLayout

    private val music = mutableListOf<Uri>()
    private val videos = mutableListOf<Uri>()
    private var tab = "Music"

    private val musicPicker =
        registerForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) {
            music.addAll(it)
            refresh()
        }

    private val videoPicker =
        registerForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) {
            videos.addAll(it)
            refresh()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        player = ExoPlayer.Builder(this).build()

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 25, 20, 15)
            setBackgroundColor(0xFF090D18.toInt())
        }

        setContentView(page)

        page.addView(TextView(this).apply {
            text = "ROYAL MEDIA PLAYER"
            textSize = 25f
            setTextColor(0xFFB9A7FF.toInt())
        })

        val tabs = LinearLayout(this)
        page.addView(tabs)

        tabs.addView(button("MUSIC") {
            tab = "Music"
            refresh()
        })

        tabs.addView(button("VIDEOS") {
            tab = "Videos"
            refresh()
        })

        playerView = PlayerView(this).apply {
            player = this@MainActivity.player
            useController = true
        }

        page.addView(playerView,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 500
            )
        )

        page.addView(button("ADD FILES") {
            if (tab == "Music") {
                musicPicker.launch(arrayOf("audio/*"))
            } else {
                videoPicker.launch(arrayOf("video/*"))
            }
        })

        page.addView(button("PLAY ALL") {
            val items = if (tab == "Music") music else videos
            if (items.isNotEmpty()) {
                player.setMediaItems(items.map {
                    MediaItem.fromUri(it)
                })
                player.prepare()
                player.play()
            }
        })

        listBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val scroll = ScrollView(this)
        scroll.addView(listBox)

        page.addView(scroll,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
        )

        refresh()
    }

    private fun button(label: String, action: () -> Unit): Button {
        return Button(this).apply {
            text = label
            setTextColor(0xFFFFFFFF.toInt())
            setBackgroundColor(0xFF6D55D8.toInt())
            setOnClickListener { action() }
        }
    }

    private fun refresh() {
        listBox.removeAllViews()

        val items = if (tab == "Music") music else videos

        items.forEachIndexed { index, uri ->
            val name = uri.lastPathSegment ?: "Media ${index + 1}"

            listBox.addView(button(name) {
                player.setMediaItem(MediaItem.fromUri(uri))
                player.prepare()
                player.play()
            })
        }
    }

    override fun onDestroy() {
        player.release()
        super.onDestroy()
    }
}


package com.example.login_page.ui.fragment

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.VideoView
import androidx.core.net.toUri
import androidx.fragment.app.Fragment
import com.example.login_page.R

class DashBoardFragment : Fragment(R.layout.fragment_dash_board) {

    private lateinit var videoView: VideoView

    private var isVideoPrepared = false

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize VideoView from XML
        videoView = view.findViewById(R.id.video_dashboard)

        // Start dashboard video
        setupDashboardVideo()
    }

    // Configure and play the local video
    private fun setupDashboardVideo() {

        val videoUri =
            "android.resource://${requireContext().packageName}/${R.raw.visited}".toUri()

        videoView.setVideoURI(videoUri)

        // Start video after preparation
        videoView.setOnPreparedListener { mediaPlayer ->

            mediaPlayer.isLooping = true

            isVideoPrepared = true

            videoView.start()
        }

        // Handle video playback errors
        videoView.setOnErrorListener { _, what, extra ->

            Log.e(
                "DashboardVideo",
                "Video playback error: $what, $extra"
            )

            true
        }
    }

    // Pause video when leaving the dashboard
    override fun onPause() {
        super.onPause()

        if (::videoView.isInitialized && isVideoPrepared) {
            videoView.pause()
        }
    }

    // Resume video when returning to dashboard
    override fun onResume() {
        super.onResume()

        if (::videoView.isInitialized && isVideoPrepared) {
            videoView.start()
        }
    }

    // Release video resources when the view is destroyed
    override fun onDestroyView() {

        if (::videoView.isInitialized) {
            videoView.stopPlayback()
            isVideoPrepared = false
        }

        super.onDestroyView()
    }
}

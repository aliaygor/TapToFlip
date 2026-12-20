package com.aliaygor.taptoflip

import android.net.Uri

internal data class FriendChallenge(val mode: GameMode, val score: Int) {
    fun link(): String = Uri.Builder().scheme("taptoflip").authority("challenge")
        .appendQueryParameter("mode", mode.name)
        .appendQueryParameter("score", score.toString()).build().toString()

    companion object {
        fun from(uri: Uri?): FriendChallenge? {
            if (uri?.scheme != "taptoflip" || uri.host != "challenge") return null
            val mode = GameMode.entries.firstOrNull { it.name == uri.getQueryParameter("mode") }
                ?: return null
            if (mode != GameMode.CLASSIC) return null
            val score = uri.getQueryParameter("score")?.toIntOrNull()?.takeIf { it > 0 } ?: return null
            return FriendChallenge(mode, score)
        }
    }
}

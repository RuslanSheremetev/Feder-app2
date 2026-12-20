package com.feder.compose.audio

object VoiceChain {
    data class Track(val id: Long, val fullUrl: String, val sender: String, val time: String)

    private var tracks: List<Track> = emptyList()
    private var pos: Int = -1

    fun setChain(newTracks: List<Track>, startId: Long) {
        tracks = newTracks
        pos = tracks.indexOfFirst { it.id == startId }
    }

    fun clear() {
        tracks = emptyList()
        pos = -1
    }

    fun next(): Track? {
        if (tracks.isEmpty()) return null
        val np = pos + 1
        if (np >= tracks.size) {
            clear()
            return null
        }
        pos = np
        return tracks[pos]
    }

    fun active(): Boolean = pos in tracks.indices
}

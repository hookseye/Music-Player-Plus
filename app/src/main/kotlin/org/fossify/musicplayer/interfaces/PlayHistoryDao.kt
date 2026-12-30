package org.fossify.musicplayer.interfaces

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import org.fossify.musicplayer.models.PlayHistoryItem
import org.fossify.musicplayer.models.Track

// The tracks table has one row per playlist for the same song, so only the newest row of each song is used.
private const val TRACKS_WITH_HISTORY = "SELECT tracks.* FROM tracks " +
    "INNER JOIN play_history ON play_history.path = tracks.path " +
    "WHERE tracks.id IN (SELECT MAX(id) FROM tracks GROUP BY path)"

@Dao
interface PlayHistoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(item: PlayHistoryItem)

    @Query("SELECT * FROM play_history WHERE path = :path")
    fun getItem(path: String): PlayHistoryItem?

    @Query("$TRACKS_WITH_HISTORY ORDER BY last_played DESC LIMIT :limit")
    fun getRecentlyPlayed(limit: Int): List<Track>

    @Query("$TRACKS_WITH_HISTORY ORDER BY play_count DESC, last_played DESC LIMIT :limit")
    fun getMostPlayed(limit: Int): List<Track>

    @Query("UPDATE OR REPLACE play_history SET path = :newPath WHERE path = :oldPath")
    fun updatePath(oldPath: String, newPath: String)

    @Query("DELETE FROM play_history")
    fun deleteAll()
}

package org.fossify.musicplayer.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

// Uses the path as the key because MediaStore IDs change when files are scanned again.
@Entity(tableName = "play_history")
data class PlayHistoryItem(
    @PrimaryKey @ColumnInfo(name = "path") val path: String,
    @ColumnInfo(name = "last_played") val lastPlayed: Long,
    @ColumnInfo(name = "play_count") val playCount: Int
)

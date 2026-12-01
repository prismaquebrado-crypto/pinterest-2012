package me.pin2012
import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.provider.MediaStore.Images.Media as M

data class Pin(val id: Long, val uri: Uri, val album: String, val date: Long, val ratio: Float)
data class Board(val name: String, val pins: List<Pin>)

object Media {
    fun load(c: Context): List<Pin> {
        val out = mutableListOf<Pin>()
        val proj = arrayOf(M._ID, M.BUCKET_DISPLAY_NAME, M.DATE_ADDED, M.WIDTH, M.HEIGHT)
        c.contentResolver.query(M.EXTERNAL_CONTENT_URI, proj, null, null, "${M.DATE_ADDED} DESC")?.use { q ->
            while (q.moveToNext()) {
                val id = q.getLong(0); val w = q.getInt(3); val h = q.getInt(4)
                out.add(Pin(id, ContentUris.withAppendedId(M.EXTERNAL_CONTENT_URI, id), q.getString(1) ?: "Fotos", q.getLong(2),
                    if (w > 0 && h > 0) (w.toFloat() / h).coerceIn(0.5f, 1.6f) else 1f))
            }
        }
        return out
    }
    fun boards(p: List<Pin>) = p.groupBy { it.album }.map { Board(it.key, it.value) }.sortedByDescending { it.pins.size }
    fun likes(c: Context): Set<String> = c.getSharedPreferences("p", 0).getStringSet("likes", emptySet()) ?: emptySet()
    fun saveLikes(c: Context, s: Set<String>) = c.getSharedPreferences("p", 0).edit().putStringSet("likes", s).apply()
}

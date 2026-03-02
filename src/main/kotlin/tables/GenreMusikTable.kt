package org.delcom.tables

import org.jetbrains.exposed.dao.id.UUIDTable
import org.jetbrains.exposed.sql.kotlin.datetime.timestamp

object GenreMusikTable : UUIDTable("genre_musik") {
    val nama = varchar("nama", 100)
    val pathGambar = varchar("path_gambar", 255)
    val deskripsi = text("deskripsi")
    val contohArtis = text("contoh_artis")
    val asalUsul = text("asal_usul")
    val createdAt = timestamp("created_at")
    val updatedAt = timestamp("updated_at")
}
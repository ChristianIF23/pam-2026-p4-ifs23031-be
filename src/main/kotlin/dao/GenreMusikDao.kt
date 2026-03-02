package org.delcom.dao

import org.delcom.tables.GenreMusikTable
import org.jetbrains.exposed.dao.Entity
import org.jetbrains.exposed.dao.EntityClass
import org.jetbrains.exposed.dao.id.EntityID
import java.util.UUID

class GenreMusikDao(id: EntityID<UUID>) : Entity<UUID>(id) {
    companion object : EntityClass<UUID, GenreMusikDao>(GenreMusikTable)

    var nama by GenreMusikTable.nama
    var pathGambar by GenreMusikTable.pathGambar
    var deskripsi by GenreMusikTable.deskripsi
    var contohArtis by GenreMusikTable.contohArtis
    var asalUsul by GenreMusikTable.asalUsul
    var createdAt by GenreMusikTable.createdAt
    var updatedAt by GenreMusikTable.updatedAt
}

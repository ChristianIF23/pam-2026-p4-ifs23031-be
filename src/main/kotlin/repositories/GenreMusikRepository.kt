package org.delcom.repositories

import org.delcom.dao.GenreMusikDao
import org.delcom.entities.GenreMusik
import org.delcom.helpers.daoToModel
import org.delcom.helpers.suspendTransaction
import org.delcom.tables.GenreMusikTable
import org.jetbrains.exposed.sql.SortOrder
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.lowerCase
import java.util.UUID

class GenreMusikRepository : IGenreMusikRepository {
    override suspend fun getGenreMusiks(search: String): List<GenreMusik> = suspendTransaction {
        if (search.isBlank()) {
            GenreMusikDao.all()
                .orderBy(GenreMusikTable.createdAt to SortOrder.DESC)
                .limit(20)
                .map(::daoToModel)
        } else {
            val keyword = "%${search.lowercase()}%"

            GenreMusikDao
                .find {
                    GenreMusikTable.nama.lowerCase() like keyword
                }
                .orderBy(GenreMusikTable.nama to SortOrder.ASC)
                .limit(20)
                .map(::daoToModel)
        }
    }

    override suspend fun getGenreMusikById(id: String): GenreMusik? = suspendTransaction {
        GenreMusikDao
            .find { (GenreMusikTable.id eq UUID.fromString(id)) }
            .limit(1)
            .map(::daoToModel)
            .firstOrNull()
    }

    override suspend fun getGenreMusikByName(name: String): GenreMusik? = suspendTransaction {
        GenreMusikDao
            .find { (GenreMusikTable.nama eq name) }
            .limit(1)
            .map(::daoToModel)
            .firstOrNull()
    }

    override suspend fun addGenreMusik(genreMusik: GenreMusik): String = suspendTransaction {
        val genreMusikDao = GenreMusikDao.new {
            nama = genreMusik.nama
            pathGambar = genreMusik.pathGambar
            deskripsi = genreMusik.deskripsi
            contohArtis = genreMusik.contohArtis
            asalUsul = genreMusik.asalUsul
            createdAt = genreMusik.createdAt
            updatedAt = genreMusik.updatedAt
        }

        genreMusikDao.id.value.toString()
    }

    override suspend fun updateGenreMusik(id: String, newGenreMusik: GenreMusik): Boolean = suspendTransaction {
        val genreMusikDao = GenreMusikDao
            .find { GenreMusikTable.id eq UUID.fromString(id) }
            .limit(1)
            .firstOrNull()

        if (genreMusikDao != null) {
            genreMusikDao.nama = newGenreMusik.nama
            genreMusikDao.pathGambar = newGenreMusik.pathGambar
            genreMusikDao.deskripsi = newGenreMusik.deskripsi
            genreMusikDao.contohArtis = newGenreMusik.contohArtis
            genreMusikDao.asalUsul = newGenreMusik.asalUsul
            genreMusikDao.updatedAt = newGenreMusik.updatedAt
            true
        } else {
            false
        }
    }

    override suspend fun removeGenreMusik(id: String): Boolean = suspendTransaction {
        val rowsDeleted = GenreMusikTable.deleteWhere {
            GenreMusikTable.id eq UUID.fromString(id)
        }
        rowsDeleted == 1
    }
}

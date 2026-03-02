package org.delcom.repositories

import org.delcom.entities.GenreMusik

interface IGenreMusikRepository {
    suspend fun getGenreMusiks(search: String): List<GenreMusik>
    suspend fun getGenreMusikById(id: String): GenreMusik?
    suspend fun getGenreMusikByName(name: String): GenreMusik?
    suspend fun addGenreMusik(genreMusik: GenreMusik): String
    suspend fun updateGenreMusik(id: String, newGenreMusik: GenreMusik): Boolean
    suspend fun removeGenreMusik(id: String): Boolean
}

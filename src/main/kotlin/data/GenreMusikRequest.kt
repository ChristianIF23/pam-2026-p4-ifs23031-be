package org.delcom.data

import kotlinx.serialization.Serializable
import org.delcom.entities.GenreMusik

@Serializable
data class GenreMusikRequest(
    var nama: String = "",
    var deskripsi: String = "",
    var contohArtis: String = "",
    var asalUsul: String = "",
    var pathGambar: String = "",
) {
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "nama" to nama,
            "deskripsi" to deskripsi,
            "contohArtis" to contohArtis,
            "asalUsul" to asalUsul,
            "pathGambar" to pathGambar
        )
    }

    fun toEntity(): GenreMusik {
        return GenreMusik(
            nama = nama,
            pathGambar = pathGambar,
            deskripsi = deskripsi,
            contohArtis = contohArtis,
            asalUsul = asalUsul,
        )
    }
}

package org.delcom.services

import io.ktor.http.*
import io.ktor.http.content.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.util.cio.*
import io.ktor.utils.io.*
import org.delcom.data.AppException
import org.delcom.data.DataResponse
import org.delcom.data.GenreMusikRequest
import org.delcom.helpers.ValidatorHelper
import org.delcom.repositories.IGenreMusikRepository
import java.io.File
import java.util.*

class GenreMusikService(private val genreMusikRepository: IGenreMusikRepository) {
    // Mengambil semua data genre musik
    suspend fun getAllGenreMusik(call: ApplicationCall) {
        val search = call.request.queryParameters["search"] ?: ""

        val genreMusiks = genreMusikRepository.getGenreMusiks(search)

        val response = DataResponse(
            "success",
            "Berhasil mengambil daftar genre musik",
            mapOf(Pair("genreMusiks", genreMusiks))
        )
        call.respond(response)
    }

    // Mengambil data genre musik berdasarkan id
    suspend fun getGenreMusikById(call: ApplicationCall) {
        val id = call.parameters["id"]
            ?: throw AppException(400, "ID genre musik tidak boleh kosong!")

        val genreMusik = genreMusikRepository.getGenreMusikById(id) ?: throw AppException(404, "Data genre musik tidak tersedia!")

        val response = DataResponse(
            "success",
            "Berhasil mengambil data genre musik",
            mapOf(Pair("genreMusik", genreMusik))
        )
        call.respond(response)
    }

    // Ambil data request
    private suspend fun getGenreMusikRequest(call: ApplicationCall): GenreMusikRequest {
        // Buat object penampung
        val genreMusikReq = GenreMusikRequest()

        val multipartData = call.receiveMultipart(formFieldLimit = 1024 * 1024 * 5)
        multipartData.forEachPart { part ->
            when (part) {
                // Ambil request berupa teks
                is PartData.FormItem -> {
                    when (part.name) {
                        "nama" -> genreMusikReq.nama = part.value.trim()
                        "deskripsi" -> genreMusikReq.deskripsi = part.value
                        "contohArtis" -> genreMusikReq.contohArtis = part.value
                        "asalUsul" -> genreMusikReq.asalUsul = part.value
                    }
                }

                // Upload file
                is PartData.FileItem -> {
                    val ext = part.originalFileName
                        ?.substringAfterLast('.', "")
                        ?.let { if (it.isNotEmpty()) ".$it" else "" }
                        ?: ""

                    val fileName = UUID.randomUUID().toString() + ext
                    val filePath = "uploads/genre-musik/$fileName"

                    val file = File(filePath)
                    file.parentFile.mkdirs() // pastikan folder ada

                    part.provider().copyAndClose(file.writeChannel())
                    genreMusikReq.pathGambar = filePath
                }

                else -> {}
            }

            part.dispose()
        }

        return genreMusikReq
    }

    // Validasi request data dari pengguna
    private fun validateGenreMusikRequest(genreMusikReq: GenreMusikRequest) {
        val validatorHelper = ValidatorHelper(genreMusikReq.toMap())
        validatorHelper.required("nama", "Nama tidak boleh kosong")
        validatorHelper.required("deskripsi", "Deskripsi tidak boleh kosong")
        validatorHelper.required("contohArtis", "Contoh Artis tidak boleh kosong")
        validatorHelper.required("asalUsul", "Asal Usul tidak boleh kosong")
        validatorHelper.required("pathGambar", "Gambar tidak boleh kosong")
        validatorHelper.validate()

        val file = File(genreMusikReq.pathGambar)
        if (!file.exists()) {
            throw AppException(400, "Gambar genre musik gagal diupload!")
        }
    }

    // Menambahkan data genre musik
    suspend fun createGenreMusik(call: ApplicationCall) {
        // Ambil data request
        val genreMusikReq = getGenreMusikRequest(call)

        // Validasi request
        validateGenreMusikRequest(genreMusikReq)

        // periksa genre musik dengan nama yang sama
        val existGenreMusik = genreMusikRepository.getGenreMusikByName(genreMusikReq.nama)
        if (existGenreMusik != null) {
            val tmpFile = File(genreMusikReq.pathGambar)
            if (tmpFile.exists()) {
                tmpFile.delete()
            }
            throw AppException(409, "Genre musik dengan nama ini sudah terdaftar!")
        }

        val genreMusikId = genreMusikRepository.addGenreMusik(
            genreMusikReq.toEntity()
        )

        val response = DataResponse(
            "success",
            "Berhasil menambahkan data genre musik",
            mapOf(Pair("genreMusikId", genreMusikId))
        )
        call.respond(response)
    }

    // Mengubah data genre musik
    suspend fun updateGenreMusik(call: ApplicationCall) {
        val id = call.parameters["id"]
            ?: throw AppException(400, "ID genre musik tidak boleh kosong!")

        val oldGenreMusik = genreMusikRepository.getGenreMusikById(id) ?: throw AppException(404, "Data genre musik tidak tersedia!")

        // Ambil data request
        val genreMusikReq = getGenreMusikRequest(call)

        if (genreMusikReq.pathGambar.isEmpty()) {
            genreMusikReq.pathGambar = oldGenreMusik.pathGambar
        }

        // Validasi request
        validateGenreMusikRequest(genreMusikReq)

        // periksa genre musik dengan nama yang sama jika nama diubah
        if (genreMusikReq.nama != oldGenreMusik.nama) {
            val existGenreMusik = genreMusikRepository.getGenreMusikByName(genreMusikReq.nama)
            if (existGenreMusik != null) {
                val tmpFile = File(genreMusikReq.pathGambar)
                if (tmpFile.exists()) {
                    tmpFile.delete()
                }
                throw AppException(409, "Genre musik dengan nama ini sudah terdaftar!")
            }
        }

        // Hapus gambar lama jika mengupload file baru
        if (genreMusikReq.pathGambar != oldGenreMusik.pathGambar) {
            val oldFile = File(oldGenreMusik.pathGambar)
            if (oldFile.exists()) {
                oldFile.delete()
            }
        }

        val isUpdated = genreMusikRepository.updateGenreMusik(
            id, genreMusikReq.toEntity()
        )
        if (!isUpdated) {
            throw AppException(400, "Gagal memperbarui data genre musik!")
        }

        val response = DataResponse(
            "success",
            "Berhasil mengubah data genre musik",
            null
        )
        call.respond(response)
    }

    // Menghapus data genre musik
    suspend fun deleteGenreMusik(call: ApplicationCall) {
        val id = call.parameters["id"]
            ?: throw AppException(400, "ID genre musik tidak boleh kosong!")

        val oldGenreMusik = genreMusikRepository.getGenreMusikById(id) ?: throw AppException(404, "Data genre musik tidak tersedia!")

        val oldFile = File(oldGenreMusik.pathGambar)

        val isDeleted = genreMusikRepository.removeGenreMusik(id)
        if (!isDeleted) {
            throw AppException(400, "Gagal menghapus data genre musik!")
        }

        // Hapus data gambar jika data genre musik sudah dihapus
        if (oldFile.exists()) {
            oldFile.delete()
        }

        val response = DataResponse(
            "success",
            "Berhasil menghapus data genre musik",
            null
        )
        call.respond(response)
    }

    // Mengambil gambar genre musik
    suspend fun getGenreMusikImage(call: ApplicationCall) {
        val id = call.parameters["id"]
            ?: return call.respond(HttpStatusCode.BadRequest)

        val genreMusik = genreMusikRepository.getGenreMusikById(id)
            ?: return call.respond(HttpStatusCode.NotFound)

        val file = File(genreMusik.pathGambar)

        if (!file.exists()) {
            return call.respond(HttpStatusCode.NotFound)
        }

        call.respondFile(file)
    }
}

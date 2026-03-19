package org.delcom.services

import io.ktor.http.*
import io.ktor.http.content.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.util.cio.*
import io.ktor.utils.io.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.delcom.data.AppException
import org.delcom.data.DataResponse
import org.delcom.data.PetRequest
import org.delcom.helpers.ServiceHelper
import org.delcom.helpers.ValidatorHelper
import org.delcom.repositories.IPetRepository
import org.delcom.repositories.IUserRepository
import java.io.File
import java.util.*

class PetService(
    private val userRepo: IUserRepository,
    private val petRepo: IPetRepository
) {
    suspend fun getAll(call: ApplicationCall) {
        val user = ServiceHelper.getAuthUser(call, userRepo)
        val search = call.request.queryParameters["search"] ?: ""
        val page = call.request.queryParameters["page"]?.toIntOrNull() ?: 1
        val perPage = call.request.queryParameters["perPage"]?.toIntOrNull() ?: 10
        val status = call.request.queryParameters["status"]
        val listingType = call.request.queryParameters["listingType"]

        val pets = petRepo.getAll(user.id, search, page, perPage, status, listingType)

        val response = DataResponse(
            "success",
            "Berhasil mengambil daftar hewan",
            mapOf(Pair("pets", pets))
        )
        call.respond(response)
    }

    suspend fun getStats(call: ApplicationCall) {
        val user = ServiceHelper.getAuthUser(call, userRepo)
        val stats = petRepo.getHomeStats(user.id)

        val response = DataResponse(
            "success",
            "Berhasil mengambil statistik hewan",
            mapOf(Pair("stats", stats))
        )
        call.respond(response)
    }

    suspend fun getById(call: ApplicationCall) {
        val petId = call.parameters["id"]
            ?: throw AppException(400, "Data hewan tidak valid!")

        val user = ServiceHelper.getAuthUser(call, userRepo)

        val pet = petRepo.getById(petId)
        if (pet == null || pet.userId != user.id) {
            throw AppException(404, "Data hewan tidak tersedia!")
        }

        val response = DataResponse(
            "success",
            "Berhasil mengambil data hewan",
            mapOf(Pair("pet", pet))
        )
        call.respond(response)
    }

    suspend fun putCover(call: ApplicationCall) {
        val petId = call.parameters["id"]
            ?: throw AppException(400, "Data hewan tidak valid!")

        val user = ServiceHelper.getAuthUser(call, userRepo)
        val request = PetRequest()
        request.userId = user.id

        val multipartData = call.receiveMultipart(formFieldLimit = 1024 * 1024 * 5)
        multipartData.forEachPart { part ->
            when (part) {
                is PartData.FileItem -> {
                    val ext = part.originalFileName
                        ?.substringAfterLast('.', "")
                        ?.let { if (it.isNotEmpty()) ".$it" else "" }
                        ?: ""

                    val fileName = UUID.randomUUID().toString() + ext
                    val filePath = "uploads/pets/$fileName"

                    withContext(Dispatchers.IO) {
                        val file = File(filePath)
                        file.parentFile.mkdirs()
                        part.provider().copyAndClose(file.writeChannel())
                        request.cover = filePath
                    }
                }
                else -> {}
            }
            part.dispose()
        }

        if (request.cover == null) throw AppException(404, "Foto hewan tidak tersedia!")
        val newFile = File(request.cover!!)
        if (!newFile.exists()) throw AppException(404, "Foto hewan gagal diunggah!")

        val oldPet = petRepo.getById(petId)
        if (oldPet == null || oldPet.userId != user.id) {
            throw AppException(404, "Data hewan tidak tersedia!")
        }

        request.title = oldPet.title
        request.description = oldPet.description
        request.status = oldPet.status
        request.species = oldPet.species
        request.breed = oldPet.breed
        request.age = oldPet.age
        request.price = oldPet.price
        request.location = oldPet.location
        request.listingType = oldPet.listingType

        val isUpdated = petRepo.update(user.id, petId, request.toEntity())
        if (!isUpdated) throw AppException(400, "Gagal memperbarui foto hewan!")

        if (oldPet.cover != null) {
            val oldFile = File(oldPet.cover!!)
            if (oldFile.exists()) oldFile.delete()
        }

        val response = DataResponse("success", "Berhasil mengubah foto hewan", null)
        call.respond(response)
    }

    suspend fun post(call: ApplicationCall) {
        val user = ServiceHelper.getAuthUser(call, userRepo)
        val request = call.receive<PetRequest>()
        request.userId = user.id

        val validator = ValidatorHelper(request.toMap())
        validator.required("title", "Nama hewan tidak boleh kosong")
        validator.required("description", "Deskripsi tidak boleh kosong")
        validator.required("status", "Status tidak boleh kosong")
        validator.required("species", "Jenis hewan tidak boleh kosong")
        validator.required("breed", "Ras hewan tidak boleh kosong")
        validator.required("age", "Usia hewan tidak boleh kosong")
        validator.required("price", "Harga tidak boleh kosong")
        validator.required("location", "Lokasi tidak boleh kosong")
        validator.required("listingType", "Tipe listing tidak boleh kosong")
        validator.validate()

        val petId = petRepo.create(request.toEntity())

        val response = DataResponse(
            "success",
            "Berhasil menambahkan data hewan",
            mapOf(Pair("petId", petId))
        )
        call.respond(response)
    }

    suspend fun put(call: ApplicationCall) {
        val petId = call.parameters["id"]
            ?: throw AppException(400, "Data hewan tidak valid!")

        val user = ServiceHelper.getAuthUser(call, userRepo)
        val request = call.receive<PetRequest>()
        request.userId = user.id

        val validator = ValidatorHelper(request.toMap())
        validator.required("title", "Nama hewan tidak boleh kosong")
        validator.required("description", "Deskripsi tidak boleh kosong")
        validator.required("status", "Status tidak boleh kosong")
        validator.required("species", "Jenis hewan tidak boleh kosong")
        validator.required("breed", "Ras hewan tidak boleh kosong")
        validator.required("age", "Usia hewan tidak boleh kosong")
        validator.required("price", "Harga tidak boleh kosong")
        validator.required("location", "Lokasi tidak boleh kosong")
        validator.required("listingType", "Tipe listing tidak boleh kosong")
        validator.validate()

        val oldPet = petRepo.getById(petId)
        if (oldPet == null || oldPet.userId != user.id) {
            throw AppException(404, "Data hewan tidak tersedia!")
        }
        request.cover = oldPet.cover

        val isUpdated = petRepo.update(user.id, petId, request.toEntity())
        if (!isUpdated) throw AppException(400, "Gagal memperbarui data hewan!")

        val response = DataResponse("success", "Berhasil mengubah data hewan", null)
        call.respond(response)
    }

    suspend fun delete(call: ApplicationCall) {
        val petId = call.parameters["id"]
            ?: throw AppException(400, "Data hewan tidak valid!")

        val user = ServiceHelper.getAuthUser(call, userRepo)

        val oldPet = petRepo.getById(petId)
        if (oldPet == null || oldPet.userId != user.id) {
            throw AppException(404, "Data hewan tidak tersedia!")
        }

        val isDeleted = petRepo.delete(user.id, petId)
        if (!isDeleted) throw AppException(400, "Gagal menghapus data hewan!")

        if (oldPet.cover != null) {
            val oldFile = File(oldPet.cover!!)
            if (oldFile.exists()) oldFile.delete()
        }

        val response = DataResponse("success", "Berhasil menghapus data hewan", null)
        call.respond(response)
    }

    suspend fun getCover(call: ApplicationCall) {
        val petId = call.parameters["id"]
            ?: throw AppException(400, "Data hewan tidak valid!")

        val pet = petRepo.getById(petId)
            ?: return call.respond(HttpStatusCode.NotFound)

        if (pet.cover == null) throw AppException(404, "Hewan belum memiliki foto")

        val file = File(pet.cover!!)
        if (!file.exists()) throw AppException(404, "Foto hewan tidak tersedia")

        call.respondFile(file)
    }
}

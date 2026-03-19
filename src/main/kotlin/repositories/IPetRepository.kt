package org.delcom.repositories

import org.delcom.entities.Pet

interface IPetRepository {
    suspend fun getAll(userId: String, search: String, page: Int, perPage: Int, status: String?, listingType: String?): List<Pet>
    suspend fun getHomeStats(userId: String): Map<String, Long>
    suspend fun getById(petId: String): Pet?
    suspend fun create(pet: Pet): String
    suspend fun update(userId: String, petId: String, newPet: Pet): Boolean
    suspend fun delete(userId: String, petId: String): Boolean
}

package org.delcom.repositories

import org.delcom.dao.PetDAO
import org.delcom.entities.Pet
import org.delcom.helpers.suspendTransaction
import org.delcom.helpers.petDAOToModel
import org.delcom.tables.PetTable
import org.jetbrains.exposed.sql.SortOrder
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.lowerCase
import java.util.*

class PetRepository : IPetRepository {
    override suspend fun getAll(userId: String, search: String, page: Int, perPage: Int, status: String?, listingType: String?): List<Pet> = suspendTransaction {
        val query = if (search.isBlank()) {
            PetDAO.find {
                var op: org.jetbrains.exposed.sql.Op<Boolean> = (PetTable.userId eq UUID.fromString(userId))
                if (status != null) op = op and (PetTable.status eq status)
                if (listingType != null) op = op and (PetTable.listingType eq listingType)
                op
            }
        } else {
            val keyword = "%${search.lowercase()}%"
            PetDAO.find {
                var op: org.jetbrains.exposed.sql.Op<Boolean> = (PetTable.userId eq UUID.fromString(userId)) and (PetTable.title.lowerCase() like keyword)
                if (status != null) op = op and (PetTable.status eq status)
                if (listingType != null) op = op and (PetTable.listingType eq listingType)
                op
            }
        }

        query.orderBy(PetTable.createdAt to SortOrder.DESC)
            .limit(perPage).offset(((page - 1) * perPage).toLong()).map(::petDAOToModel)
    }

    override suspend fun getHomeStats(userId: String): Map<String, Long> = suspendTransaction {
        val total = PetDAO.find { PetTable.userId eq UUID.fromString(userId) }.count()
        val available = PetDAO.find { (PetTable.userId eq UUID.fromString(userId)) and (PetTable.status eq "tersedia") }.count()
        val adopted = PetDAO.find { (PetTable.userId eq UUID.fromString(userId)) and (PetTable.status eq "diadopsi") }.count()
        val sold = PetDAO.find { (PetTable.userId eq UUID.fromString(userId)) and (PetTable.status eq "terjual") }.count()

        mapOf("total" to total, "available" to available, "adopted" to adopted, "sold" to sold)
    }

    override suspend fun getById(petId: String): Pet? = suspendTransaction {
        PetDAO
            .find { (PetTable.id eq UUID.fromString(petId)) }
            .limit(1)
            .map(::petDAOToModel)
            .firstOrNull()
    }

    override suspend fun create(pet: Pet): String = suspendTransaction {
        val petDAO = PetDAO.new {
            userId = UUID.fromString(pet.userId)
            title = pet.title
            description = pet.description
            cover = pet.cover
            status = pet.status
            species = pet.species
            breed = pet.breed
            age = pet.age
            price = pet.price
            location = pet.location
            listingType = pet.listingType
            createdAt = pet.createdAt
            updatedAt = pet.updatedAt
        }
        petDAO.id.value.toString()
    }

    override suspend fun update(userId: String, petId: String, newPet: Pet): Boolean = suspendTransaction {
        val petDAO = PetDAO
            .find {
                (PetTable.id eq UUID.fromString(petId)) and
                        (PetTable.userId eq UUID.fromString(userId))
            }
            .limit(1)
            .firstOrNull()

        if (petDAO != null) {
            petDAO.title = newPet.title
            petDAO.description = newPet.description
            petDAO.cover = newPet.cover
            petDAO.status = newPet.status
            petDAO.species = newPet.species
            petDAO.breed = newPet.breed
            petDAO.age = newPet.age
            petDAO.price = newPet.price
            petDAO.location = newPet.location
            petDAO.listingType = newPet.listingType
            petDAO.updatedAt = newPet.updatedAt
            true
        } else {
            false
        }
    }

    override suspend fun delete(userId: String, petId: String): Boolean = suspendTransaction {
        val rowsDeleted = PetTable.deleteWhere {
            (PetTable.id eq UUID.fromString(petId)) and
                    (PetTable.userId eq UUID.fromString(userId))
        }
        rowsDeleted >= 1
    }
}

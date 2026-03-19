package org.delcom.dao

import org.delcom.tables.PetTable
import org.jetbrains.exposed.dao.id.EntityID
import org.jetbrains.exposed.dao.Entity
import org.jetbrains.exposed.dao.EntityClass
import java.util.UUID

class PetDAO(id: EntityID<UUID>) : Entity<UUID>(id) {
    companion object : EntityClass<UUID, PetDAO>(PetTable)

    var userId by PetTable.userId
    var title by PetTable.title
    var description by PetTable.description
    var cover by PetTable.cover

    var status by PetTable.status
    var species by PetTable.species
    var breed by PetTable.breed
    var age by PetTable.age
    var price by PetTable.price
    var location by PetTable.location
    var listingType by PetTable.listingType

    var createdAt by PetTable.createdAt
    var updatedAt by PetTable.updatedAt
}

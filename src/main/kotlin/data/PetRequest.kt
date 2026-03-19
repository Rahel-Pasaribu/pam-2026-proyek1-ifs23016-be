package org.delcom.data

import kotlinx.datetime.Clock
import kotlinx.serialization.Serializable
import org.delcom.entities.Pet

@Serializable
data class PetRequest(
    var userId: String = "",
    var title: String = "",
    var description: String = "",
    var cover: String? = null,

    var status: String = "tersedia",
    var species: String = "",
    var breed: String = "",
    var age: String = "",
    var price: String = "",
    var location: String = "",
    var listingType: String = "adopsi"
) {
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "userId" to userId,
            "title" to title,
            "description" to description,
            "cover" to cover,
            "status" to status,
            "species" to species,
            "breed" to breed,
            "age" to age,
            "price" to price,
            "location" to location,
            "listingType" to listingType
        )
    }

    fun toEntity(): Pet {
        return Pet(
            userId = userId,
            title = title,
            description = description,
            cover = cover,
            status = status,
            species = species,
            breed = breed,
            age = age,
            price = price,
            location = location,
            listingType = listingType,
            updatedAt = Clock.System.now()
        )
    }
}

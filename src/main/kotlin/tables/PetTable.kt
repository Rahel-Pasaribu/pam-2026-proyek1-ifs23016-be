package org.delcom.tables

import org.jetbrains.exposed.dao.id.UUIDTable
import org.jetbrains.exposed.sql.kotlin.datetime.timestamp

object PetTable : UUIDTable("pets") {
    val userId = uuid("user_id")
    val title = varchar("title", 100)
    val description = text("description")
    val cover = text("cover").nullable()

    val status = varchar("status", 50).default("tersedia")
    val species = varchar("species", 100)
    val breed = varchar("breed", 100)
    val age = varchar("age", 50)
    val price = varchar("price", 100)
    val location = varchar("location", 255)
    val listingType = varchar("listing_type", 50).default("adopsi")

    val createdAt = timestamp("created_at")
    val updatedAt = timestamp("updated_at")
}

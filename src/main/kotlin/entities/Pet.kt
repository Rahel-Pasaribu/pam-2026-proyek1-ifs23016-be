package org.delcom.entities

import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class Pet(
    var id: String = UUID.randomUUID().toString(),
    var userId: String,
    var title: String,          // Nama hewan
    var description: String,    // Deskripsi hewan
    var cover: String?,         // Foto hewan

    var status: String = "tersedia",    // tersedia | diadopsi | terjual
    var species: String,                // Jenis hewan: kucing, anjing, kelinci, dll
    var breed: String,                  // Ras hewan
    var age: String,                    // Usia hewan
    var price: String,                  // Harga (0 = gratis/adopsi)
    var location: String,               // Lokasi penjual/pengadopsi
    var listingType: String = "adopsi", // adopsi | jual

    @Contextual val createdAt: Instant = Clock.System.now(),
    @Contextual var updatedAt: Instant = Clock.System.now(),
)

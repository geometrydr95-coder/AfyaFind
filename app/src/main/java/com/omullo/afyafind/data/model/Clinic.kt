package com.omullo.afyafind.data.model

import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class Clinic(
    @get:PropertyName("id") @set:PropertyName("id") var id: String = "",
    @get:PropertyName("name") @set:PropertyName("name") var name: String = "",
    @get:PropertyName("county") @set:PropertyName("county") var county: String = "",
    @get:PropertyName("town") @set:PropertyName("town") var town: String = "",
    @get:PropertyName("services") @set:PropertyName("services") var services: List<String> = emptyList(),
    @get:PropertyName("costMin") @set:PropertyName("costMin") var costMin: Int = 0,
    @get:PropertyName("costMax") @set:PropertyName("costMax") var costMax: Int = 0,
    @get:PropertyName("phone") @set:PropertyName("phone") var phone: String = "",
    @get:PropertyName("hours") @set:PropertyName("hours") var hours: String = "",
    @get:PropertyName("description") @set:PropertyName("description") var description: String = "",
    @get:PropertyName("imageUrl") @set:PropertyName("imageUrl") var imageUrl: String = "",
    @get:PropertyName("rating") @set:PropertyName("rating") var rating: Double = 0.0,
    @get:PropertyName("submittedBy") @set:PropertyName("submittedBy") var submittedBy: String = "",
    @get:PropertyName("status") @set:PropertyName("status") var status: String = "pending",
    @get:PropertyName("createdAt") @set:PropertyName("createdAt") @ServerTimestamp var createdAt: Date? = null
)

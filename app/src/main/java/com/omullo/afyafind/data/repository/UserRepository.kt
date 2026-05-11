package com.omullo.afyafind.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.omullo.afyafind.data.model.User
import kotlinx.coroutines.tasks.await

class UserRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    suspend fun getUser(uid: String): User? = try {
        firestore.collection("users").document(uid).get().await().toObject(User::class.java)
    } catch (e: Exception) {
        null
    }

    suspend fun updateUser(user: User): Result<Unit> = try {
        firestore.collection("users").document(user.uid).set(user).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}

package com.omullo.afyafind.data.repository

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.omullo.afyafind.data.model.Clinic
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class ClinicRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val tag = "ClinicRepository"
    private val collectionName = "clinic" // Standardized collection name

    // Premium Feature: Automatic Image Optimization Helper
    private fun optimizeImageUrl(url: String): String {
        return if (url.contains("cloudinary.com")) {
            // f_auto: choose best format (webp/avif)
            // q_auto: automatic compression
            // w_800: resize to 800px width for mobile efficiency
            if (url.contains("/upload/")) {
                url.replace("/upload/", "/upload/f_auto,q_auto,w_800/")
            } else {
                url
            }
        } else {
            url
        }
    }

    fun getClinic(): Flow<List<Clinic>> = callbackFlow {
        Log.d(tag, "Starting getClinic listener...")
        val subscription = firestore.collection(collectionName)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(tag, "Error fetching clinic", error)
                    close(error)
                    return@addSnapshotListener
                }

                val clinic = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Clinic::class.java)?.copy(
                        id = doc.id,
                        imageUrl = optimizeImageUrl(
                            doc.toObject(Clinic::class.java)?.imageUrl ?: ""
                        )
                    )
                } ?: emptyList()
                Log.d(tag, "Fetched ${clinic.size} clinic")
                trySend(clinic)
            }
        awaitClose { subscription.remove() }
    }

    fun getUserClinic(uid: String): Flow<List<Clinic>> = callbackFlow {
        if (uid.isBlank()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val subscription = firestore.collection(collectionName)
            .whereEqualTo("submittedBy", uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(tag, "Error fetching user clinic for $uid", error)
                    return@addSnapshotListener
                }
                val clinic = snapshot?.toObjects(Clinic::class.java)?.map { clinic ->
                    clinic.copy(imageUrl = optimizeImageUrl(clinic.imageUrl))
                } ?: emptyList()
                trySend(clinic)
            }
        awaitClose { subscription.remove() }
    }

    suspend fun getClinicById(id: String): Clinic? = try {
        val doc = firestore.collection(collectionName).document(id).get().await()
        doc.toObject(Clinic::class.java)?.copy(
            id = doc.id,
            imageUrl = optimizeImageUrl(
                doc.toObject(Clinic::class.java)?.imageUrl ?: ""
            )
        )
    } catch (e: Exception) {
        Log.e(tag, "Error getting clinic by id: $id", e)
        null
    }

    suspend fun submitClinic(clinic: Clinic): Result<Unit> = try {
        val docRef = firestore.collection(collectionName).document()
        val clinicWithId = clinic.copy(id = docRef.id)
        
        docRef.set(clinicWithId).await()
        Log.d(tag, "Firestore document created: ${docRef.id}")
        Result.success(Unit)
    } catch (e: Exception) {
        Log.e(tag, "SUBMISSION_FAILURE: ${e.message}", e)
        Result.failure(e)
    }
}

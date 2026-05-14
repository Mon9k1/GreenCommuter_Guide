package com.example.greencommuterguide.data.repository

import com.example.greencommuterguide.data.model.Buddy
import com.example.greencommuterguide.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirebaseRepository {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    fun getCurrentUserUid(): String? = auth.currentUser?.uid

    suspend fun getUserData(): User? {
        val uid = getCurrentUserUid() ?: return null
        return try {
            val snapshot = db.collection("users").document(uid).get().await()
            snapshot.toObject(User::class.java)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun getAllBuddies(): List<Buddy> {
        val currentUid = getCurrentUserUid()
        return try {
            val snapshot = db.collection("users").get().await()
            snapshot.documents.mapNotNull { doc ->
                val user = doc.toObject(User::class.java)
                if (user != null && user.uid != currentUid) {
                    Buddy(
                        id = user.uid,
                        name = user.name,
                        distance = "${(1..5).random()}.${(0..9).random()} km away",
                        status = listOf("Online", "Riding", "Offline").random(),
                        profileImage = user.profileImage
                    )
                } else null
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun updateUserStats(distance: Double, co2: Double) {
        val uid = getCurrentUserUid() ?: return
        val user = getUserData() ?: return
        
        val updatedUser = user.copy(
            totalDistance = user.totalDistance + distance,
            totalCO2 = user.totalCO2 + co2
        )
        db.collection("users").document(uid).set(updatedUser).await()
    }
}

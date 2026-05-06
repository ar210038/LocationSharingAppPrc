package com.example.locationsharingappprc

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class UserRepository {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val collectionName = "AppUsers"

    fun registerUser(email: String, password: String, onComplete: (Boolean, String?) -> Unit) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val userId = result.user?.uid ?: return@addOnSuccessListener
                val displayName = email.substringBefore("@")
                val user = AppUser(
                    userId = userId,
                    userEmail = email,
                    displayName = displayName
                )
                db.collection(collectionName).document(userId).set(user)
                    .addOnSuccessListener {
                        onComplete(true, null)
                    }
                    .addOnFailureListener { e ->
                        onComplete(false, e.message)
                    }
            }
            .addOnFailureListener { e ->
                onComplete(false, e.message)
            }
    }

    fun loginUser(email: String, password: String, onComplete: (Boolean, String?) -> Unit) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { _ ->
                onComplete(true, null)
            }
            .addOnFailureListener { e ->
                onComplete(false, e.message)
            }
    }

    fun logout() {
        auth.signOut()
    }

    fun getCurrentUserId(): String? = auth.currentUser?.uid

    fun getCurrentUserEmail(): String? = auth.currentUser?.email

    fun getUserById(uid: String, onComplete: (AppUser?) -> Unit) {
        db.collection(collectionName).document(uid).get()
            .addOnSuccessListener { doc ->
                onComplete(doc.toObject(AppUser::class.java))
            }
            .addOnFailureListener {
                onComplete(null)
            }
    }

    fun getUserLive(uid: String, onUpdate: (AppUser?) -> Unit): ListenerRegistration {
        return db.collection(collectionName).document(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                onUpdate(snapshot?.toObject(AppUser::class.java))
            }
    }

    fun getAllUsers(onComplete: (List<AppUser>) -> Unit) {
        db.collection(collectionName).get()
            .addOnSuccessListener { snapshot ->
                val list = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(AppUser::class.java)
                }
                onComplete(list)
            }
            .addOnFailureListener {
                onComplete(emptyList())
            }
    }

    fun getAllUsersLive(onUpdate: (List<AppUser>) -> Unit): ListenerRegistration {
        return db.collection(collectionName).addSnapshotListener { snapshot, error ->
            if (error != null) return@addSnapshotListener
            val list = snapshot?.documents?.mapNotNull { it.toObject(AppUser::class.java) } ?: emptyList()
            onUpdate(list)
        }
    }

    fun updateDisplayName(userId: String, displayName: String, onComplete: (Boolean) -> Unit) {
        db.collection(collectionName).document(userId).update("displayName", displayName)
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    fun updateLocation(userId: String, lat: Double, lng: Double) {
        val updates = mapOf(
            "latitude" to lat,
            "longitude" to lng
        )
        db.collection(collectionName).document(userId).update(updates)
    }

    fun updateLocationAuto(context: Context, onComplete: (Boolean) -> Unit) {
        val uid = getCurrentUserId() ?: return onComplete(false)
        val fusedLocation = LocationServices.getFusedLocationProviderClient(context)

        if (androidx.core.app.ActivityCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && androidx.core.app.ActivityCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return onComplete(false)
        }

        fusedLocation.lastLocation.addOnSuccessListener { loc ->
            if (loc != null) {
                updateLocation(uid, loc.latitude, loc.longitude)
                onComplete(true)
            } else {
                fusedLocation.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                    .addOnSuccessListener { freshLoc ->
                        if (freshLoc != null) {
                            updateLocation(uid, freshLoc.latitude, freshLoc.longitude)
                            onComplete(true)
                        } else {
                            onComplete(false)
                        }
                    }
                    .addOnFailureListener { onComplete(false) }
            }
        }.addOnFailureListener {
            onComplete(false)
        }
    }

    fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Float {
        val results = FloatArray(1)
        Location.distanceBetween(lat1, lon1, lat2, lon2, results)
        return results[0]
    }
}
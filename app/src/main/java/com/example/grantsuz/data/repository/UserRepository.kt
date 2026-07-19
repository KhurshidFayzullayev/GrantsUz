package com.example.grantsuz.data.repository

import com.example.grantsuz.data.model.User
import com.example.grantsuz.data.remote.FirebaseService
import com.google.firebase.auth.ktx.auth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class UserRepository {

    private val auth = Firebase.auth

    fun getUserProfile(): Flow<Result<User?>> = callbackFlow {
        val uid = auth.currentUser?.uid ?: run {
            trySend(Result.success(null)); close(); return@callbackFlow
        }
        val listener = object : ValueEventListener {
            override fun onDataChange(s: DataSnapshot) {
                trySend(Result.success(s.getValue(User::class.java)))
            }
            override fun onCancelled(e: DatabaseError) {
                trySend(Result.failure(Exception(e.message)))
            }
        }
        FirebaseService.usersRef.child(uid).addValueEventListener(listener)
        awaitClose { FirebaseService.usersRef.child(uid).removeEventListener(listener) }
    }

    suspend fun toggleSavedGrant(grantId: String): Result<Unit> = runCatching {
        val uid = auth.currentUser?.uid ?: throw Exception("Not logged in")
        val ref = FirebaseService.usersRef.child(uid).child("savedGrants")
        val snapshot = ref.get().await()
        val current = snapshot.children.mapNotNull { it.getValue(String::class.java) }.toMutableList()
        if (current.contains(grantId)) current.remove(grantId) else current.add(grantId)
        ref.setValue(current).await()
    }

    suspend fun createOrUpdateUser(): Result<Unit> = runCatching {
        val firebaseUser = auth.currentUser ?: throw Exception("Not logged in")
        val uid = firebaseUser.uid
        val existing = FirebaseService.usersRef.child(uid).get().await()
        if (!existing.exists()) {
            val user = User(
                uid = uid,
                displayName = firebaseUser.displayName ?: "",
                email = firebaseUser.email ?: "",
                photoUrl = firebaseUser.photoUrl?.toString() ?: ""
            )
            FirebaseService.usersRef.child(uid).setValue(user).await()
        }
    }
}
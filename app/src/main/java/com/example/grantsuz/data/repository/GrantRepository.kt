package com.example.grantsuz.data.repository

import androidx.paging.*
import com.example.grantsuz.data.model.Grant
import com.example.grantsuz.data.paging.GrantPagingSource
import com.example.grantsuz.data.remote.FirebaseService
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.tasks.await

class GrantRepository {

    // Paging flow — used by HomeViewModel
    fun getGrantsPaged(
        category: String = "all",
        searchQuery: String = ""
    ): Flow<PagingData<Grant>> = Pager(
        config = PagingConfig(
            pageSize = 10,
            prefetchDistance = 3,
            enablePlaceholders = false,
            initialLoadSize = 20
        ),
        pagingSourceFactory = {
            GrantPagingSource(
                grantsRef = FirebaseService.grantsRef,
                category = category,
                searchQuery = searchQuery
            )
        }
    ).flow

    // Regular flow — used by SavedViewModel & worker
    fun getGrants(): Flow<Result<List<Grant>>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val grants = snapshot.children.mapNotNull {
                    it.getValue(Grant::class.java)
                }
                trySend(Result.success(grants))
            }
            override fun onCancelled(error: DatabaseError) {
                trySend(Result.failure(Exception(error.message)))
            }
        }
        FirebaseService.grantsRef.addValueEventListener(listener)
        awaitClose { FirebaseService.grantsRef.removeEventListener(listener) }
    }

    fun getGrantById(id: String): Flow<Result<Grant?>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                trySend(Result.success(snapshot.getValue(Grant::class.java)))
            }
            override fun onCancelled(error: DatabaseError) {
                trySend(Result.failure(Exception(error.message)))
            }
        }
        FirebaseService.grantsRef.child(id).addValueEventListener(listener)
        awaitClose { FirebaseService.grantsRef.child(id).removeEventListener(listener) }
    }
}
package com.example.grantsuz.data.remote

import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase

object FirebaseService {
    val database = Firebase.database.reference
    val grantsRef = database.child("grants")
    val usersRef  = database.child("users")
}
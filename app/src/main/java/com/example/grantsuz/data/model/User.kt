package com.example.grantsuz.data.model

data class User(
    val uid: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val savedGrants: List<String> = emptyList()
)
package com.example.grantsuz.data.model


data class Grant(
    val id: String = "",
    val title: String = "",
    val organization: String = "",
    val country: String = "",
    val degree: String = "",
    val category: String = "",
    val deadline: String = "",
    val description: String = "",
    val link: String = "",
    val isVerified: Boolean = false,
    val imageUrl: String = ""
)
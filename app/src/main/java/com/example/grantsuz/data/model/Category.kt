package com.example.grantsuz.data.model

data class Category(
    val id: String,
    val label: String
)

val grantCategories = listOf(
    Category("all",            "All"),
    Category("Full Funding",   "Full Funding"),
    Category("Partial Funding","Partial Funding"),
    Category("Research",       "Research"),
    Category("Exchange",       "Exchange"),
    Category("Undergraduate",  "Undergraduate")
)
package com.example.nourishlink

data class FoodBankItem(
    val id: String = "",
    val name: String = "",
    val type: String = "",
    val country: String = "",
    val address: String = "",
    val phone: String = "",
    val urgentNeeds: List<String> = emptyList(),
    val verified: Boolean = false
)

data class DonationItem(
    val id: String = "",
    val title: String = "",
    val donorId: String = "",
    val donorName: String = "",
    val destinationId: String = "",
    val destinationName: String = "",
    val quantity: String = "",
    val description: String = "",
    var status: String = "Pledged"
)

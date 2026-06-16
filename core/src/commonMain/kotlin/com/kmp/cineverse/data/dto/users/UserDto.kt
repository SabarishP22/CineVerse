package com.kmp.cineverse.data.dto.users

import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    val id: String,
    val first_name: String = "",
    val middle_name: String = "",
    val last_name: String = "",
    val email: String = "",
    val username: String = "",
    val role: String = "",
    val profile_pic: String? = null,
    val contact: ContactDto? = null,
    val address: AddressDto? = null,
)

@Serializable
data class ContactDto(
    val id: String = "",
    val personal: String = "",
    val home: String = "",
    val work: String = "",
    val email: String = "",
)

@Serializable
data class AddressDto(
    val id: String = "",
    val street: String = "",
    val city: String = "",
    val province_state: String = "",
    val zip: String = "",
    val country: String = "",
)

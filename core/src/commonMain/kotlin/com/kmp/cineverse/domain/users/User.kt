package com.kmp.cineverse.domain.users

data class UserContact(
    val personal: String,
    val home: String,
    val work: String,
    val email: String,
)

data class UserAddress(
    val street: String,
    val city: String,
    val provinceState: String,
    val zip: String,
    val country: String,
)

data class User(
    val id: String,
    val firstName: String,
    val middleName: String,
    val lastName: String,
    val email: String,
    val username: String,
    val role: String,
    val profilePic: String?,
    val contact: UserContact,
    val address: UserAddress,
) {
    val fullName: String
        get() = listOf(firstName, middleName, lastName).filter { it.isNotBlank() }.joinToString(" ")

    val company: String get() = role
}

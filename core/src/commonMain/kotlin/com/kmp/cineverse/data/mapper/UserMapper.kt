package com.kmp.cineverse.data.mapper

import com.kmp.cineverse.data.dto.users.AddressDto
import com.kmp.cineverse.data.dto.users.ContactDto
import com.kmp.cineverse.data.dto.users.UserDto
import com.kmp.cineverse.domain.users.User
import com.kmp.cineverse.domain.users.UserAddress
import com.kmp.cineverse.domain.users.UserContact

fun UserDto.toDomain(): User = User(
    id = id,
    firstName = first_name,
    middleName = middle_name,
    lastName = last_name,
    email = email,
    username = username,
    role = role,
    profilePic = profile_pic,
    contact = contact?.toDomain() ?: UserContact("", "", "", email),
    address = address?.toDomain() ?: UserAddress("", "", "", "", ""),
)

fun ContactDto.toDomain(): UserContact = UserContact(
    personal = personal,
    home = home,
    work = work,
    email = email,
)

fun AddressDto.toDomain(): UserAddress = UserAddress(
    street = street,
    city = city,
    provinceState = province_state,
    zip = zip,
    country = country,
)

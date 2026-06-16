package com.kmp.cineverse.data.dto.jobs

import kotlinx.serialization.Serializable

@Serializable
data class JobDto(
    val id: String,
    val title: String = "",
    val description: String = "",
    val company: String = "",
    val location: String = "",
    val salary_from: Int = 0,
    val salary_to: Int = 0,
    val employment_type: String = "",
    val qualifications: String = "[]",
    val contact: String = "",
    val job_category: String = "",
    val is_remote_work: Int = 0,
    val number_of_opening: Int = 0,
    val application_deadline: String = "",
)

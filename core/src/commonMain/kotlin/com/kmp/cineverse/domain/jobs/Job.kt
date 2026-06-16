package com.kmp.cineverse.domain.jobs

data class Job(
    val id: String,
    val title: String,
    val description: String,
    val company: String,
    val location: String,
    val salaryFrom: Int,
    val salaryTo: Int,
    val employmentType: String,
    val qualifications: List<String>,
    val contact: String,
    val category: String,
    val isRemote: Boolean,
    val openings: Int,
    val applicationDeadline: String,
)

package com.kmp.cineverse.data.mapper

import com.kmp.cineverse.data.dto.jobs.JobDto
import com.kmp.cineverse.domain.jobs.Job
import kotlinx.serialization.json.Json

private val json = Json { ignoreUnknownKeys = true }

fun JobDto.toDomain(): Job = Job(
    id = id,
    title = title,
    description = description,
    company = company,
    location = location,
    salaryFrom = salary_from,
    salaryTo = salary_to,
    employmentType = employment_type,
    qualifications = parseQualifications(qualifications),
    contact = contact,
    category = job_category,
    isRemote = is_remote_work != 0,
    openings = number_of_opening,
    applicationDeadline = application_deadline,
)

private fun parseQualifications(raw: String): List<String> {
    return try {
        json.decodeFromString<List<String>>(raw)
    } catch (_: Exception) {
        emptyList()
    }
}

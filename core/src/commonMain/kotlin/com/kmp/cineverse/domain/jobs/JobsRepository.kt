package com.kmp.cineverse.domain.jobs

import com.kmp.cineverse.core.common.AppResult

interface JobsRepository {
    suspend fun getJobs(): AppResult<List<Job>>
    suspend fun getJobById(id: String): AppResult<Job>
    fun searchJobs(query: String): List<Job>
}

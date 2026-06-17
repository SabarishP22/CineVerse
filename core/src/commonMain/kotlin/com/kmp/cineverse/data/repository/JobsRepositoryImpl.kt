package com.kmp.cineverse.data.repository

import com.kmp.cineverse.core.common.AppResult
import com.kmp.cineverse.data.mapper.toDomain
import com.kmp.cineverse.data.remote.ContentApiService
import com.kmp.cineverse.domain.jobs.Job
import com.kmp.cineverse.domain.jobs.JobsRepository

class JobsRepositoryImpl(
    private val apiService: ContentApiService,
) : JobsRepository {
    private val cache = linkedMapOf<String, Job>()

    override suspend fun getJobs(): AppResult<List<Job>> = try {
        if (cache.isNotEmpty()) {
            return AppResult.Success(cache.values.toList())
        }
        val jobs = apiService.getJobs().map { it.toDomain() }
        jobs.forEach { cache[it.id] = it }
        if (jobs.isEmpty()) AppResult.Empty else AppResult.Success(jobs)
    } catch (e: Exception) {
        AppResult.Error(e.message ?: "Failed to load jobs", e)
    }

    override suspend fun getJobById(id: String): AppResult<Job> {
        cache[id]?.let { return AppResult.Success(it) }
        return when (val result = getJobs()) {
            is AppResult.Success -> cache[id]?.let { AppResult.Success(it) }
                ?: AppResult.Error("Job not found")
            is AppResult.Error -> result
            AppResult.Empty -> AppResult.Error("Job not found")
            AppResult.Loading -> AppResult.Error("Unexpected loading state")
        }
    }

    override fun searchJobs(query: String): List<Job> {
        if (query.isBlank()) return emptyList()
        val q = query.lowercase()
        return cache.values.filter {
            it.title.lowercase().contains(q) ||
                it.company.lowercase().contains(q) ||
                it.location.lowercase().contains(q)
        }
    }
}

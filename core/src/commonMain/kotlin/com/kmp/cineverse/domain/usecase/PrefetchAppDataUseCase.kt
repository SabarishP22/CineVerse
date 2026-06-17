package com.kmp.cineverse.domain.usecase

import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

/**
 * Warms in-memory caches for every main tab as early as possible so first tab visits
 * can render from cache instead of waiting on network.
 */
class PrefetchAppDataUseCase(
    private val getMoviesUseCase: GetMoviesUseCase,
    private val getProductsUseCase: GetProductsUseCase,
    private val getJobsUseCase: GetJobsUseCase,
    private val getUsersUseCase: GetUsersUseCase,
    private val getTodosUseCase: GetTodosUseCase,
    private val getCartsUseCase: GetCartsUseCase,
    private val getPhotosUseCase: GetPhotosUseCase,
    private val getBlogsUseCase: GetBlogsUseCase,
) {
    suspend operator fun invoke() = coroutineScope {
        val movies = async { getMoviesUseCase(page = 1) }
        val products = async { getProductsUseCase() }
        val jobs = async { getJobsUseCase() }
        val users = async { getUsersUseCase() }
        val todos = async { getTodosUseCase() }
        val carts = async { getCartsUseCase() }
        val photos = async { getPhotosUseCase() }
        val blogs = async { getBlogsUseCase() }

        movies.await()
        products.await()
        jobs.await()
        users.await()
        todos.await()
        carts.await()
        photos.await()
        blogs.await()
    }
}

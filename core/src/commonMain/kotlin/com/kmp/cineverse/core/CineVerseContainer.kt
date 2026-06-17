package com.kmp.cineverse.core

import com.kmp.cineverse.core.network.createHttpClient
import com.kmp.cineverse.data.remote.ContentApiService
import com.kmp.cineverse.data.remote.MovieApiService
import com.kmp.cineverse.data.repository.BlogsRepositoryImpl
import com.kmp.cineverse.data.repository.CartsRepositoryImpl
import com.kmp.cineverse.data.repository.JobsRepositoryImpl
import com.kmp.cineverse.data.repository.MovieRepositoryImpl
import com.kmp.cineverse.data.repository.PhotosRepositoryImpl
import com.kmp.cineverse.data.repository.ProductsRepositoryImpl
import com.kmp.cineverse.data.repository.TodosRepositoryImpl
import com.kmp.cineverse.data.repository.UsersRepositoryImpl
import com.kmp.cineverse.domain.blogs.BlogsRepository
import com.kmp.cineverse.domain.carts.CartsRepository
import com.kmp.cineverse.domain.jobs.JobsRepository
import com.kmp.cineverse.domain.photos.PhotosRepository
import com.kmp.cineverse.domain.products.ProductsRepository
import com.kmp.cineverse.domain.repository.MovieRepository
import com.kmp.cineverse.domain.todos.TodosRepository
import com.kmp.cineverse.domain.usecase.GenreFilterUseCase
import com.kmp.cineverse.domain.usecase.GetBlogDetailsUseCase
import com.kmp.cineverse.domain.usecase.GetBlogsUseCase
import com.kmp.cineverse.domain.usecase.GetCartsUseCase
import com.kmp.cineverse.domain.usecase.GetJobDetailsUseCase
import com.kmp.cineverse.domain.usecase.GetJobsUseCase
import com.kmp.cineverse.domain.usecase.GetMovieDetailsUseCase
import com.kmp.cineverse.domain.usecase.GetMoviesUseCase
import com.kmp.cineverse.domain.usecase.GetPhotoDetailsUseCase
import com.kmp.cineverse.domain.usecase.GetPhotosUseCase
import com.kmp.cineverse.domain.usecase.GetProductDetailsUseCase
import com.kmp.cineverse.domain.usecase.GetProductsUseCase
import com.kmp.cineverse.domain.usecase.GetSimilarMoviesUseCase
import com.kmp.cineverse.domain.usecase.GetTodosUseCase
import com.kmp.cineverse.domain.usecase.GetUserDetailsUseCase
import com.kmp.cineverse.domain.usecase.GetUsersUseCase
import com.kmp.cineverse.domain.usecase.GlobalSearchUseCase
import com.kmp.cineverse.domain.usecase.PrefetchAppDataUseCase
import com.kmp.cineverse.domain.usecase.SearchMoviesUseCase
import com.kmp.cineverse.domain.usecase.WarmGlobalSearchCacheUseCase
import com.kmp.cineverse.domain.usecase.WarmSearchCacheUseCase
import com.kmp.cineverse.domain.users.UsersRepository

class CineVerseContainer {
    private val httpClient = createHttpClient()
    private val movieApiService = MovieApiService(httpClient)
    private val contentApiService = ContentApiService(httpClient)

    val movieRepository: MovieRepository = MovieRepositoryImpl(movieApiService)
    val usersRepository: UsersRepository = UsersRepositoryImpl(contentApiService)
    val todosRepository: TodosRepository = TodosRepositoryImpl(contentApiService)
    val productsRepository: ProductsRepository = ProductsRepositoryImpl(contentApiService)
    val cartsRepository: CartsRepository = CartsRepositoryImpl(contentApiService)
    val photosRepository: PhotosRepository = PhotosRepositoryImpl(contentApiService)
    val jobsRepository: JobsRepository = JobsRepositoryImpl(contentApiService)
    val blogsRepository: BlogsRepository = BlogsRepositoryImpl(contentApiService)

    val getMoviesUseCase = GetMoviesUseCase(movieRepository)
    val getMovieDetailsUseCase = GetMovieDetailsUseCase(movieRepository)
    val searchMoviesUseCase = SearchMoviesUseCase(movieRepository)
    val warmSearchCacheUseCase = WarmSearchCacheUseCase(movieRepository)
    val getSimilarMoviesUseCase = GetSimilarMoviesUseCase(movieRepository)
    val genreFilterUseCase = GenreFilterUseCase()

    val getUsersUseCase = GetUsersUseCase(usersRepository)
    val getUserDetailsUseCase = GetUserDetailsUseCase(usersRepository)
    val getTodosUseCase = GetTodosUseCase(todosRepository)
    val getProductsUseCase = GetProductsUseCase(productsRepository)
    val getProductDetailsUseCase = GetProductDetailsUseCase(productsRepository)
    val getCartsUseCase = GetCartsUseCase(cartsRepository)
    val getPhotosUseCase = GetPhotosUseCase(photosRepository)
    val getPhotoDetailsUseCase = GetPhotoDetailsUseCase(photosRepository)
    val getJobsUseCase = GetJobsUseCase(jobsRepository)
    val getJobDetailsUseCase = GetJobDetailsUseCase(jobsRepository)
    val getBlogsUseCase = GetBlogsUseCase(blogsRepository)
    val getBlogDetailsUseCase = GetBlogDetailsUseCase(blogsRepository)

    val warmGlobalSearchCacheUseCase = WarmGlobalSearchCacheUseCase(
        movieRepository, productsRepository, jobsRepository, photosRepository, blogsRepository,
    )
    val globalSearchUseCase = GlobalSearchUseCase(
        movieRepository, productsRepository, jobsRepository, photosRepository, blogsRepository,
    )

    val prefetchAppDataUseCase = PrefetchAppDataUseCase(
        getMoviesUseCase = getMoviesUseCase,
        getProductsUseCase = getProductsUseCase,
        getJobsUseCase = getJobsUseCase,
        getUsersUseCase = getUsersUseCase,
        getTodosUseCase = getTodosUseCase,
        getCartsUseCase = getCartsUseCase,
        getPhotosUseCase = getPhotosUseCase,
        getBlogsUseCase = getBlogsUseCase,
    )
}

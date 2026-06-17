package com.kmp.cineverse.domain.usecase

import com.kmp.cineverse.core.common.AppResult
import com.kmp.cineverse.domain.blogs.Blog
import com.kmp.cineverse.domain.blogs.BlogsRepository
import com.kmp.cineverse.domain.jobs.Job
import com.kmp.cineverse.domain.jobs.JobsRepository
import com.kmp.cineverse.domain.products.Product
import com.kmp.cineverse.domain.products.ProductsRepository
import com.kmp.cineverse.domain.repository.MovieRepository
import com.kmp.cineverse.domain.todos.Todo
import com.kmp.cineverse.domain.todos.TodosRepository
import com.kmp.cineverse.domain.users.User
import com.kmp.cineverse.domain.users.UsersRepository
import com.kmp.cineverse.domain.carts.Cart
import com.kmp.cineverse.domain.carts.CartsRepository
import com.kmp.cineverse.domain.photos.Photo
import com.kmp.cineverse.domain.photos.PhotosRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

class GetUsersUseCase(private val repository: UsersRepository) {
    suspend operator fun invoke(): AppResult<List<User>> = repository.getUsers()
}

class GetUserDetailsUseCase(private val repository: UsersRepository) {
    suspend operator fun invoke(id: String): AppResult<User> = repository.getUserById(id)
}

class GetTodosUseCase(private val repository: TodosRepository) {
    suspend operator fun invoke(): AppResult<List<Todo>> = repository.getTodos()
}

class GetProductsUseCase(private val repository: ProductsRepository) {
    suspend operator fun invoke(): AppResult<List<Product>> = repository.getProducts()
}

class GetProductDetailsUseCase(private val repository: ProductsRepository) {
    suspend operator fun invoke(id: String): AppResult<Product> = repository.getProductById(id)
}

class GetCartsUseCase(private val repository: CartsRepository) {
    suspend operator fun invoke(): AppResult<List<Cart>> = repository.getCarts()
}

class GetPhotosUseCase(private val repository: PhotosRepository) {
    suspend operator fun invoke(): AppResult<List<Photo>> = repository.getPhotos()
}

class GetPhotoDetailsUseCase(private val repository: PhotosRepository) {
    suspend operator fun invoke(id: String): AppResult<Photo> = repository.getPhotoById(id)
}

class GetJobsUseCase(private val repository: JobsRepository) {
    suspend operator fun invoke(): AppResult<List<Job>> = repository.getJobs()
}

class GetJobDetailsUseCase(private val repository: JobsRepository) {
    suspend operator fun invoke(id: String): AppResult<Job> = repository.getJobById(id)
}

class GetBlogsUseCase(private val repository: BlogsRepository) {
    suspend operator fun invoke(): AppResult<List<Blog>> = repository.getBlogs()
}

class GetBlogDetailsUseCase(private val repository: BlogsRepository) {
    suspend operator fun invoke(id: String): AppResult<Blog> = repository.getBlogById(id)
}

class WarmGlobalSearchCacheUseCase(
    private val movieRepository: MovieRepository,
    private val productsRepository: ProductsRepository,
    private val jobsRepository: JobsRepository,
    private val photosRepository: PhotosRepository,
    private val blogsRepository: BlogsRepository,
) {
    suspend operator fun invoke() = coroutineScope {
        val movies = async { movieRepository.warmSearchCache(maxPages = 1) }
        val products = async { productsRepository.getProducts() }
        val jobs = async { jobsRepository.getJobs() }
        val photos = async { photosRepository.getPhotos() }
        val blogs = async { blogsRepository.getBlogs() }
        movies.await()
        products.await()
        jobs.await()
        photos.await()
        blogs.await()
    }
}

data class GlobalSearchResults(
    val movies: List<com.kmp.cineverse.domain.model.Movie>,
    val products: List<Product>,
    val jobs: List<Job>,
    val photos: List<Photo>,
    val blogs: List<Blog>,
) {
    val isEmpty: Boolean
        get() = movies.isEmpty() && products.isEmpty() && jobs.isEmpty() &&
            photos.isEmpty() && blogs.isEmpty()

    fun countFor(category: SearchResultCategory): Int = when (category) {
        SearchResultCategory.All -> movies.size + products.size + jobs.size + photos.size + blogs.size
        SearchResultCategory.Movies -> movies.size
        SearchResultCategory.Products -> products.size
        SearchResultCategory.Jobs -> jobs.size
        SearchResultCategory.Photos -> photos.size
        SearchResultCategory.Blogs -> blogs.size
    }

    fun hasResultsFor(category: SearchResultCategory): Boolean = countFor(category) > 0
}

enum class SearchResultCategory(val label: String) {
    All("All"),
    Movies("Movies"),
    Products("Products"),
    Jobs("Jobs"),
    Photos("Photos"),
    Blogs("Blogs"),
}

class GlobalSearchUseCase(
    private val movieRepository: MovieRepository,
    private val productsRepository: ProductsRepository,
    private val jobsRepository: JobsRepository,
    private val photosRepository: PhotosRepository,
    private val blogsRepository: BlogsRepository,
) {
    suspend operator fun invoke(query: String): GlobalSearchResults {
        if (query.isBlank()) {
            return GlobalSearchResults(emptyList(), emptyList(), emptyList(), emptyList(), emptyList())
        }
        return GlobalSearchResults(
            movies = movieRepository.searchMovies(query),
            products = productsRepository.searchProducts(query),
            jobs = jobsRepository.searchJobs(query),
            photos = photosRepository.searchPhotos(query),
            blogs = blogsRepository.searchBlogs(query),
        )
    }
}

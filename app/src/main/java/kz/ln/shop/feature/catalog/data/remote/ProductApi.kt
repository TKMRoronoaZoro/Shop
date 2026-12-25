package kz.ln.shop.feature.catalog.data.remote

import kz.ln.shop.feature.catalog.data.remote.dto.CategoryDto
import kz.ln.shop.feature.catalog.data.remote.dto.ProductDto
import kz.ln.shop.feature.catalog.data.remote.dto.ProductsResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ProductApi {

    @GET("products")
    suspend fun getProducts(
        @Query("limit") limit: Int,
        @Query("skip") skip: Int
    ): ProductsResponseDto

    @GET("products/search")
    suspend fun searchProducts(
        @Query("q") query: String,
        @Query("limit") limit: Int,
        @Query("skip") skip: Int
    ): ProductsResponseDto

    @GET("products/category/{slug}")
    suspend fun getProductsByCategory(
        @Path("slug") slug: String,
        @Query("limit") limit: Int,
        @Query("skip") skip: Int
    ): ProductsResponseDto
    @GET("products/categories")
    suspend fun getCategories(): List<CategoryDto>


    @GET("products/{id}")
    suspend fun getProduct(@Path("id") id: Int): ProductDto
}
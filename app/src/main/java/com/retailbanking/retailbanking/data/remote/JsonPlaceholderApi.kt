package com.retailbanking.retailbanking.data.remote

import com.retailbanking.retailbanking.domain.model.Customer
import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class UserDto(
    val id: Int,
    val name: String,
    val username: String,
    val email: String,
    val phone: String = "",
    val website: String = "",
    val address: AddressDto? = null,
    val company: CompanyDto? = null,
)

@JsonClass(generateAdapter = true)
data class AddressDto(
    val street: String = "",
    val suite: String = "",
    val city: String = "",
    val zipcode: String = "",
)

@JsonClass(generateAdapter = true)
data class CompanyDto(
    val name: String = "",
    val catchPhrase: String = "",
)

object UserMapper {
    fun toDomain(dto: UserDto): Customer {
        val addressText = dto.address?.let { addr ->
            listOf(addr.suite, addr.street, addr.city, addr.zipcode)
                .filter { it.isNotBlank() }
                .joinToString(", ")
        }.orEmpty().ifBlank { "Not provided" }

        return Customer(
            id = dto.id,
            name = dto.name,
            username = dto.username,
            email = dto.email,
            phone = dto.phone.ifBlank { "Not provided" },
            website = dto.website.ifBlank { "Not provided" },
            addressSummary = addressText,
            companyName = dto.company?.name?.ifBlank { "Not provided" } ?: "Not provided",
            companyCatchPhrase = dto.company?.catchPhrase.orEmpty(),
        )
    }
}

interface JsonPlaceholderApi {
    @GET("users")
    suspend fun getUsers(): List<UserDto>
}

object NetworkModule {
    const val BASE_URL = "https://jsonplaceholder.typicode.com/"

    fun createApi(): JsonPlaceholderApi {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(JsonPlaceholderApi::class.java)
    }
}

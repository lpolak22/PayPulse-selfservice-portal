package com.example.paypulse.data.remote

import com.example.paypulse.data.remote.dto.AppUserDto
import com.example.paypulse.data.remote.dto.CreateAppUserRequestDto
import com.example.paypulse.data.remote.dto.PageResponseDto
import com.example.paypulse.data.remote.dto.UpdateAppUserRequestDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface UserApi {
    @GET("api/users")
    suspend fun getUsers(
        @Query("page") page: Int,
        @Query("pageSize") pageSize: Int
    ): PageResponseDto<AppUserDto>

    @GET("api/users/{id}")
    suspend fun getUser(@Path("id") id: Long): AppUserDto

    @POST("api/users")
    suspend fun createUser(@Body request: CreateAppUserRequestDto): AppUserDto

    @PATCH("api/users/{id}")
    suspend fun updateUser(@Path("id") id: Long, @Body request: UpdateAppUserRequestDto): AppUserDto

    @DELETE("api/users/{id}")
    suspend fun deleteUser(@Path("id") id: Long)
}

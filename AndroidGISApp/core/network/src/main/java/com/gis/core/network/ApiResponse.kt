package com.gis.core.network

sealed class ApiResponse<out T> {
    data class Success<T>(val data: T) : ApiResponse<T>()
    data class Error(val code: Int, val message: String) : ApiResponse<Nothing>()
    data object Loading : ApiResponse<Nothing>()
}

suspend fun <T> safeApiCall(call: suspend () -> T): ApiResponse<T> {
    return try {
        ApiResponse.Success(call())
    } catch (e: retrofit2.HttpException) {
        val errorBody = e.response()?.errorBody()?.string() ?: e.message()
        ApiResponse.Error(e.code(), errorBody)
    } catch (e: java.io.IOException) {
        ApiResponse.Error(-1, "Network error: ${e.message}")
    } catch (e: Exception) {
        ApiResponse.Error(-1, e.message ?: "Unknown error")
    }
}

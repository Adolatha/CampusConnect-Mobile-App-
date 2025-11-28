package be.howest.ti.mobilesecurity.campusconnect.data.remote

import be.howest.ti.mobilesecurity.campusconnect.data.remote.dataTransferObject.EventDto
import be.howest.ti.mobilesecurity.campusconnect.data.remote.dataTransferObject.JoinRequest
import be.howest.ti.mobilesecurity.campusconnect.data.remote.dataTransferObject.JoinResponse
import be.howest.ti.mobilesecurity.campusconnect.data.remote.dataTransferObject.LoginRequest
import be.howest.ti.mobilesecurity.campusconnect.data.remote.dataTransferObject.LoginResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path


interface ApiService {
    @POST("/api/v1/auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @GET("/api/v1/events")
    suspend fun getEvents(): List<EventDto>

    @GET("/api/v1/events/{event_id}")
    suspend fun getEvent(@Path("event_id") id: Int): EventDto

    @GET("/api/v1/auth/user")
    suspend fun getCurrentUser(): be.howest.ti.mobilesecurity.campusconnect.data.remote.dataTransferObject.UserDto

    @GET("/api/v1/user/{user_id}")
    suspend fun getUser(@Path("user_id") id: Int): be.howest.ti.mobilesecurity.campusconnect.data.remote.dataTransferObject.UserDto

    @POST("/api/v1/events/join")
    suspend fun joinEvent(@Body request: JoinRequest): JoinResponse

    @POST("/api/v1/events/leave")
    suspend fun leaveEvent(@Body request: JoinRequest): JoinResponse
}

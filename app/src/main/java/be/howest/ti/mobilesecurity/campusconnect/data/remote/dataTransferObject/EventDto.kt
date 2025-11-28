package be.howest.ti.mobilesecurity.campusconnect.data.remote.dataTransferObject

data class EventDto(
    val id: Int,
    val title: String,
    val description: String,
    val date: String,
    val time: String?,
    val location: String,
    val imageUrl: String?,
    val availableSeats: Int
)
data class LoginRequest(
    val name: String,
    val userId: Int
)

data class LoginResponse(
    val name: String,
    val token: String,
    val userId: Int
)

data class JoinRequest(
    val eventId: Int,
    val userId: Int
)

data class JoinResponse(
    val message: String,
    val success: Boolean
)
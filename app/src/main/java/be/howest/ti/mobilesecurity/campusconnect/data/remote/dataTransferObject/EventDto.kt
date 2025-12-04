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
package be.howest.ti.mobilesecurity.campusconnect.data.remote.dataTransferObject

data class MyEventsResponse(
    val userId: Int,
    val joinedEvents: List<EventDto>
)
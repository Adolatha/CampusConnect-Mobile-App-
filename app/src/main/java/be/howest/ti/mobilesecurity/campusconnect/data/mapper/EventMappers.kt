package be.howest.ti.mobilesecurity.campusconnect.data.mapper

import be.howest.ti.mobilesecurity.campusconnect.data.local.entity.EventEntity
import be.howest.ti.mobilesecurity.campusconnect.data.remote.dataTransferObject.EventDto

fun EventDto.toEntity(): EventEntity = EventEntity(
    id = id,
    title = title,
    description = description,
    date = date,
    time = time,
    location = location,
    imageUrl = imageUrl,
    availableSeats = availableSeats,
    isJoined = false
)

fun EventEntity.toDto(): EventDto = EventDto(
    id = id,
    title = title,
    description = description,
    date = date,
    time = time,
    location = location,
    imageUrl = imageUrl,
    availableSeats = availableSeats,
)
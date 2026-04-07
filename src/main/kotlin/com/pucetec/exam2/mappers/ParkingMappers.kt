package com.pucetec.exam2.mappers

import com.pucetec.exam2.dto.ParkingSpaceDTO
import com.pucetec.exam2.dto.TicketDTO
import com.pucetec.exam2.entities.ParkingSpace
import com.pucetec.exam2.entities.Ticket

object ParkingMapper {
    fun toSpaceDTO(space: ParkingSpace): ParkingSpaceDTO {
        return ParkingSpaceDTO(space.id, space.code, space.isAvailable)
    }

    fun toTicketDTO(ticket: Ticket): TicketDTO {
        return TicketDTO(
            id = ticket.id,
            plate = ticket.plate,
            entryTime = ticket.entryTime,
            exitTime = ticket.exitTime,
            spaceCode = ticket.parkingSpace.code
        )
    }
}
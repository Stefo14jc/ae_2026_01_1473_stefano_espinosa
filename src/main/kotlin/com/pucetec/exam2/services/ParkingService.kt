package com.pucetec.exam2.services

import com.pucetec.exam2.dto.ParkingSpaceDTO
import com.pucetec.exam2.dto.TicketDTO
import com.pucetec.exam2.exceptions.BusinessException
import com.pucetec.exam2.exceptions.ResourceNotFoundException
import com.pucetec.exam2.entities.Ticket
import com.pucetec.exam2.mappers.ParkingMapper
import com.pucetec.exam2.repositories.ParkingSpaceRepository
import com.pucetec.exam2.repositories.TicketRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class ParkingService(
    private val spaceRepository: ParkingSpaceRepository,
    private val ticketRepository: TicketRepository
) {
    private val log = LoggerFactory.getLogger(ParkingService::class.java)

    @Transactional(readOnly = true)
    fun getAvailableSpaces(): List<ParkingSpaceDTO> {
        log.info("Consultando espacios de estacionamiento disponibles")
        return spaceRepository.findByIsAvailableTrue().map { ParkingMapper.toSpaceDTO(it) }
    }

    @Transactional
    fun registerEntry(spaceId: Long, plate: String): TicketDTO {
        log.info("Intentando registrar entrada de vehículo con placa: {} en espacio ID: {}", plate, spaceId)

        val space = spaceRepository.findById(spaceId)
            .orElseThrow {
                log.warn("Espacio con ID {} no existe", spaceId)
                ResourceNotFoundException("Espacio de estacionamiento inexistente")
            }

        // VALIDACIÓN DE NEGOCIO ADICIONAL: Espacio ya ocupado
        if (!space.isAvailable) {
            log.warn("El espacio {} ya está ocupado", space.code)
            throw BusinessException("No se puede registrar entrada en un espacio ya ocupado")
        }

        space.isAvailable = false
        spaceRepository.save(space)

        val ticket = Ticket(plate = plate, parkingSpace = space)
        val savedTicket = ticketRepository.save(ticket)

        log.info("Entrada registrada con éxito. Ticket ID: {}", savedTicket.id)
        return ParkingMapper.toTicketDTO(savedTicket)
    }

    @Transactional
    fun registerExit(ticketId: Long): TicketDTO {
        log.info("Intentando registrar salida para el ticket ID: {}", ticketId)

        val ticket = ticketRepository.findById(ticketId)
            .orElseThrow {
                log.warn("Ticket con ID {} no existe", ticketId)
                ResourceNotFoundException("Ticket inexistente")
            }

        // VALIDACIÓN DE NEGOCIO ADICIONAL: Ticket ya cerrado
        if (ticket.exitTime != null) {
            log.warn("El ticket ID {} ya fue cerrado previamente", ticketId)
            throw BusinessException("No se puede cerrar un ticket que ya tiene hora de salida")
        }

        ticket.exitTime = LocalDateTime.now()
        ticket.parkingSpace.isAvailable = true
        spaceRepository.save(ticket.parkingSpace)

        val updatedTicket = ticketRepository.save(ticket)
        log.info("Salida registrada con éxito para el vehículo: {}", updatedTicket.plate)
        return ParkingMapper.toTicketDTO(updatedTicket)
    }
}
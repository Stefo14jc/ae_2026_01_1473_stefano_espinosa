package com.pucetec.exam2.services

import com.pucetec.exam2.entities.ParkingSpace
import com.pucetec.exam2.entities.Ticket
import com.pucetec.exam2.exceptions.BusinessException
import com.pucetec.exam2.exceptions.ResourceNotFoundException
import com.pucetec.exam2.repositories.ParkingSpaceRepository
import com.pucetec.exam2.repositories.TicketRepository
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.ArgumentMatchers.any
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.Mockito.verify
import org.mockito.junit.jupiter.MockitoExtension
import java.time.LocalDateTime
import java.util.*

@ExtendWith(MockitoExtension::class)
class ParkingServiceTest {

    @Mock
    private lateinit var spaceRepository: ParkingSpaceRepository

    @Mock
    private lateinit var ticketRepository: TicketRepository

    @InjectMocks
    private lateinit var parkingService: ParkingService

    // --- PRUEBAS PARA: getAvailableSpaces ---

    @Test
    fun `getAvailableSpaces should return list of spaces when available`() {
        val space = ParkingSpace(id = 1L, code = "A1", isAvailable = true)
        `when`(spaceRepository.findByIsAvailableTrue()).thenReturn(listOf(space))

        val result = parkingService.getAvailableSpaces()

        assertEquals(1, result.size)
        assertEquals("A1", result[0].code)
        assertTrue(result[0].isAvailable)
    }

    // --- PRUEBAS PARA: registerEntry ---

    @Test
    fun `registerEntry should return TicketDTO when data is correct`() {
        val space = ParkingSpace(id = 1L, code = "A1", isAvailable = true)
        val ticket = Ticket(id = 10L, plate = "PCX-1234", parkingSpace = space)

        `when`(spaceRepository.findById(1L)).thenReturn(Optional.of(space))
        `when`(spaceRepository.save(any(ParkingSpace::class.java))).thenReturn(space)
        `when`(ticketRepository.save(any(Ticket::class.java))).thenReturn(ticket)

        val response = parkingService.registerEntry(1L, "PCX-1234")

        assertNotNull(response)
        assertEquals(10L, response.id)
        assertEquals("PCX-1234", response.plate)
        assertEquals("A1", response.spaceCode)
    }

    @Test
    fun `registerEntry should throw ResourceNotFoundException when space does not exist`() {
        `when`(spaceRepository.findById(99L)).thenReturn(Optional.empty())

        assertThrows(ResourceNotFoundException::class.java) {
            parkingService.registerEntry(99L, "PCX-1234")
        }
    }

    @Test
    fun `registerEntry should throw BusinessException when space is already occupied`() {
        // Simula que el espacio está ocupado (isAvailable = false)
        val space = ParkingSpace(id = 1L, code = "A1", isAvailable = false)
        `when`(spaceRepository.findById(1L)).thenReturn(Optional.of(space))

        assertThrows(BusinessException::class.java) {
            parkingService.registerEntry(1L, "PCX-1234")
        }
    }

    // --- PRUEBAS PARA: registerExit ---

    @Test
    fun `registerExit should return TicketDTO closed when ticket id is valid`() {
        val space = ParkingSpace(id = 1L, code = "A1", isAvailable = false)
        // exitTime es nulo inicialmente porque el carro sigue adentro
        val ticket = Ticket(id = 10L, plate = "PCX-1234", exitTime = null, parkingSpace = space)

        `when`(ticketRepository.findById(10L)).thenReturn(Optional.of(ticket))
        `when`(spaceRepository.save(any(ParkingSpace::class.java))).thenReturn(space)
        `when`(ticketRepository.save(any(Ticket::class.java))).thenReturn(ticket)

        val response = parkingService.registerExit(10L)

        assertNotNull(response)
        assertNotNull(response.exitTime) // Verifica que se asignó la hora de salida
        assertEquals("PCX-1234", response.plate)
    }

    @Test
    fun `registerExit should throw ResourceNotFoundException when ticket does not exist`() {
        `when`(ticketRepository.findById(99L)).thenReturn(Optional.empty())

        assertThrows(ResourceNotFoundException::class.java) {
            parkingService.registerExit(99L)
        }
    }

    @Test
    fun `registerExit should throw BusinessException when ticket is already closed`() {
        val space = ParkingSpace(id = 1L, code = "A1", isAvailable = true)
        // Simula que el ticket ya tiene una fecha de salida (ya fue cobrado/cerrado)
        val ticket = Ticket(id = 10L, plate = "PCX-1234", exitTime = LocalDateTime.now(), parkingSpace = space)

        `when`(ticketRepository.findById(10L)).thenReturn(Optional.of(ticket))

        assertThrows(BusinessException::class.java) {
            parkingService.registerExit(10L)
        }
    }
}
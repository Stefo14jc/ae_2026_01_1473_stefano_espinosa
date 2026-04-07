package com.pucetec.exam2.controllers

import com.pucetec.exam2.dto.EntryRequest
import com.pucetec.exam2.dto.TicketDTO
import com.pucetec.exam2.services.ParkingService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api")
class TicketController(private val parkingService: ParkingService) {

    // endpoint PRIVADO: registrar entrada
    @PostMapping("/entry")
    fun registerEntry(@RequestBody request: EntryRequest): ResponseEntity<TicketDTO> {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(parkingService.registerEntry(request.spaceId, request.plate))
    }

    // endpoint PRIVADO: registrar salida
    @PostMapping("/exit/{ticketId}")
    fun registerExit(@PathVariable ticketId: Long): ResponseEntity<TicketDTO> {
        return ResponseEntity.ok(parkingService.registerExit(ticketId))
    }
}
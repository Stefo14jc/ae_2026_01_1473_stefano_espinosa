package com.pucetec.exam2.controllers

import com.pucetec.exam2.dto.ParkingSpaceDTO
import com.pucetec.exam2.services.ParkingService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/spaces")
class SpaceController(private val parkingService: ParkingService) {

    // endpoint PÚBLICO: consultar espacios disponibles
    @GetMapping
    fun getAvailableSpaces(): ResponseEntity<List<ParkingSpaceDTO>> {
        return ResponseEntity.ok(parkingService.getAvailableSpaces())
    }
}
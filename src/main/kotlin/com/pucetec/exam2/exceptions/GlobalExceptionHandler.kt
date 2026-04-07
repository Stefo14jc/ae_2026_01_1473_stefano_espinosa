package com.pucetec.exam2.exceptions

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import java.time.LocalDateTime

data class ErrorResponse(
    val timestamp: LocalDateTime,
    val status: Int,
    val error: String,
    val message: String
)

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(ParkingException::class)
    fun handleParkingException(ex: ParkingException): ResponseEntity<ErrorResponse> {
        val errorBody = ErrorResponse(
            timestamp = LocalDateTime.now(),
            status = ex.status.value(),
            error = ex.status.reasonPhrase,
            message = ex.message ?: "Error interno en el sistema de parking"
        )
        return ResponseEntity.status(ex.status).body(errorBody)
    }
}
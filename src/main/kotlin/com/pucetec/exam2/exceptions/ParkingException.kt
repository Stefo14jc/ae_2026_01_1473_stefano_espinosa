package com.pucetec.exam2.exceptions

import org.springframework.http.HttpStatus

open class ParkingException(val status: HttpStatus, message: String) : RuntimeException(message)


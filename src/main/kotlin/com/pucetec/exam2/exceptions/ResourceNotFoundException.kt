package com.pucetec.exam2.exceptions

import org.springframework.http.HttpStatus

class ResourceNotFoundException(message: String) : ParkingException(HttpStatus.NOT_FOUND, message)
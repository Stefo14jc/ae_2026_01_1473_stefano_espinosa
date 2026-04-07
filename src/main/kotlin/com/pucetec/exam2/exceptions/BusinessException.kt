package com.pucetec.exam2.exceptions

import org.springframework.http.HttpStatus

class BusinessException(message: String) : ParkingException(HttpStatus.BAD_REQUEST, message)
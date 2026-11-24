package com.bombombakery.app.data.model

data class DataWrapper<T>(
    val data: T,
)

data class MessageResponse(
    val message: String,
)

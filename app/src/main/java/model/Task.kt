package com.vegli.post_8_360.model

data class Task(
    var id: String = "",
    var title: String = "",
    var description: String? = "",
    var deadline: String? = "",
    var isDone: Boolean = false
)

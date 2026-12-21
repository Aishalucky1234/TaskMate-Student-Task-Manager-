package com.example.taskmate

import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Locale

object TaskValidation {

    fun isValidTitle(title: String): Boolean {
        return title.trim().isNotEmpty()
    }

    fun isValidDeadline(deadline: String): Boolean {

        val format = SimpleDateFormat(
            "dd/MM/yyyy",
            Locale.US
        ).apply {
            isLenient = false
        }

        val position = ParsePosition(0)
        val date = format.parse(deadline, position)

        return date != null &&
                position.index == deadline.length &&
                format.format(date) == deadline
    }
}
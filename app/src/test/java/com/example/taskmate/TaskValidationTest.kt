package com.example.taskmate

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TaskValidationTest {

    @Test
    fun validTitle_returnsTrue() {
        assertTrue(TaskValidation.isValidTitle("Study Android"))
    }

    @Test
    fun emptyTitle_returnsFalse() {
        assertFalse(TaskValidation.isValidTitle(""))
    }

    @Test
    fun whitespaceTitle_returnsFalse() {
        assertFalse(TaskValidation.isValidTitle("   "))
    }

    @Test
    fun validDeadline_returnsTrue() {
        assertTrue(TaskValidation.isValidDeadline("25/12/2026"))
    }

    @Test
    fun invalidDeadline_returnsFalse() {
        assertFalse(TaskValidation.isValidDeadline("32/15/2026"))
    }

    @Test
    fun wrongDateFormat_returnsFalse() {
        assertFalse(TaskValidation.isValidDeadline("2026-12-25"))
    }

    @Test
    fun incompleteDate_returnsFalse() {
        assertFalse(TaskValidation.isValidDeadline("25/12"))
    }
}
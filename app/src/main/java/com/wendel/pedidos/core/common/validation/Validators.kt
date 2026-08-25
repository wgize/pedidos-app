package com.wendel.pedidos.core.common.validation

object Validators {

    const val MIN_PASSWORD_LENGTH = 8

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.\\-]+@[A-Za-z0-9\\-]+(\\.[A-Za-z0-9\\-]+)+$")

    fun validateEmail(email: String): Boolean =
        email.isNotBlank() && EMAIL_REGEX.matches(email.trim())

    fun validatePassword(password: String): Boolean =
        password.length >= MIN_PASSWORD_LENGTH

    fun validateFullName(fullName: String): Boolean =
        fullName.trim().length >= MIN_FULL_NAME_LENGTH

    const val MIN_FULL_NAME_LENGTH = 3
}

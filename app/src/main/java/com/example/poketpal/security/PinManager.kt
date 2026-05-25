package com.example.poketpal.security

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PinManager @Inject constructor(
    private val secureStorage: SecureStorage
) {
    private val PIN_KEY = "parent_pin"

    fun setPin(pin: String) {
        secureStorage.saveString(PIN_KEY, pin)
    }

    fun verifyPin(pin: String): Boolean {
        val savedPin = secureStorage.getString(PIN_KEY)
        return savedPin == pin
    }

    fun isPinSet(): Boolean {
        return secureStorage.getString(PIN_KEY) != null
    }

    fun clearPin() {
        secureStorage.saveString(PIN_KEY, "") // Or clear specifically
    }
}

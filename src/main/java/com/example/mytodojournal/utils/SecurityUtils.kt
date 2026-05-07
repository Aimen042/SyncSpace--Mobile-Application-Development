package com.example.mytodojournal.utils

import java.security.MessageDigest

object SecurityUtils {

    fun hashPassword(password: String): String {
        return try {
            val digest = MessageDigest.getInstance("SHA-256")
            val hash = digest.digest(password.toByteArray())
            hash.joinToString("") { "%02x".format(it) }
        } catch (e: Exception) {
            password // Fallback (not secure, for demo only)
        }
    }
}
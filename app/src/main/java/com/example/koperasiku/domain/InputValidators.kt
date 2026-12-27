package com.example.koperasiku.domain

object InputValidators {
    private val nikRegex = Regex("^\\d{16}$")
    private val nameRegex = Regex("^[\\p{L}]+(?:\\s+[\\p{L}]+)*$")
    private val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun sanitizeName(raw: String): String =
        raw.filter { ch -> ch.isLetter() || ch.isWhitespace() }

    fun normalizeName(raw: String): String =
        raw.trim().replace(Regex("\\s+"), " ")

    fun validateName(raw: String): String? {
        val cleaned = normalizeName(raw)
        if (cleaned.isEmpty()) return "Nama lengkap wajib diisi"
        if (!nameRegex.matches(cleaned)) {
            return "Nama hanya boleh berisi huruf dan spasi (tanpa angka atau simbol)"
        }
        return null
    }

    fun validateNik(raw: String): String? {
        val cleaned = raw.trim()
        if (cleaned.isEmpty()) return "NIK wajib diisi"
        if (!nikRegex.matches(cleaned)) return "NIK harus berupa angka dan tepat 16 digit"
        return null
    }

    fun validateEmail(raw: String): String? {
        val cleaned = raw.trim()
        if (cleaned.isEmpty()) return "Email wajib diisi"
        if (!emailRegex.matches(cleaned)) return "Format email tidak valid"
        return null
    }

    fun validatePhone(raw: String): String? {
        val cleaned = raw.trim()
        if (cleaned.isEmpty()) return "Nomor HP wajib diisi"
        if (!cleaned.all { it.isDigit() } || cleaned.length !in 10..15) {
            return "Nomor HP harus berupa angka (10-15 digit)"
        }
        return null
    }

    fun validatePassword(raw: String): String? {
        if (raw.length < 8) return "Kata sandi minimal 8 karakter"
        return null
    }
}
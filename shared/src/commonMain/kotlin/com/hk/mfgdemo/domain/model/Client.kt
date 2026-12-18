package com.hk.mfgdemo.domain.model

data class Client(val id: String, val name: String, val phone: String)

/** Finds clients by any part of the name or phone number. */
fun List<Client>.search(query: String): List<Client> {
    val text = query.trim().toLatinDigits()
    if (text.isEmpty()) return this
    val digits = text.filter { it in '0'..'9' }
    return filter { client ->
        client.name.contains(text, ignoreCase = true) ||
            (digits.isNotEmpty() && client.phone.filter { it in '0'..'9' }.contains(digits))
    }
}

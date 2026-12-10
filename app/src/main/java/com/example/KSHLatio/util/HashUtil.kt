@file:Suppress("PackageName")

package com.example.KSHLatio.util

import java.security.MessageDigest

object HashUtil {
    /** Hash SHA-256 dalam bentuk hex, dipakai untuk password akun mode lokal. */
    fun sha256(text: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(text.toByteArray())
            .joinToString("") { "%02x".format(it) }
}

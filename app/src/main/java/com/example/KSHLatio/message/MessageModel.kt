@file:Suppress("PackageName")

package com.example.KSHLatio.message

// [P10] Data class untuk satu baris notifikasi
data class MessageModel(
    val senderName: String,
    val messageText: String,
    val avatarUrl: String,
    val waktu: String = ""
)

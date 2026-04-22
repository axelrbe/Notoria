package com.androidapp.noteapp.utils

import java.security.MessageDigest

/**
 * Hash le mot de passe avec SHA-256 et un sel pour plus de sécurité.
 */
fun hashPassword(password: String): String {
    if (password.isBlank()) return ""
    
    // Ajout d'un sel pour empêcher les attaques par table de correspondance (Rainbow Tables)
    val salt = "NoteApp_Immersive_Storage_2024_Salt"
    val bytes = (password + salt).toByteArray()
    
    val md = MessageDigest.getInstance("SHA-256")
    val digest = md.digest(bytes)
    return digest.fold("") { str, it -> str + "%02x".format(it) }
}

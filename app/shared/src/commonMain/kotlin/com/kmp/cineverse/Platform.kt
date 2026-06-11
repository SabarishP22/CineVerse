package com.kmp.cineverse

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
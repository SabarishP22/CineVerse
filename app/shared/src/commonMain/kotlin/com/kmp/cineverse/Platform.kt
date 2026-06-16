package com.kmp.cineverse

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform

/** True on desktop and web targets where wider layouts should be used. */
expect val isWideLayoutPlatform: Boolean
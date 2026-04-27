package com.example.jokesapp

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
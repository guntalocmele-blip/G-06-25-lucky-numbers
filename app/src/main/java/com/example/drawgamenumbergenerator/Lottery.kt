package com.example.drawgamenumbergenerator
data class Lottery(
    @JvmField val jackpot: Long = 0,
    @JvmField val name: String = "",
    @JvmField val next_draw: String = ""
)
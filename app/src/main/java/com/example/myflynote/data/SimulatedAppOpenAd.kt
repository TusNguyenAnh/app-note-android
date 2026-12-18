package com.example.myflynote.data

import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

internal class SimulatedAppOpenAd(private val scenario: Scenario) {
    enum class Scenario {
        READY,
        ERROR,
        TIMEOUT
    }

    suspend fun load(): Boolean {
        if (scenario == Scenario.TIMEOUT) awaitCancellation()

        delay(700.milliseconds)
        return scenario == Scenario.READY
    }
}

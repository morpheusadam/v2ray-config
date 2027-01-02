package com.v2ray.ang.dto

import java.io.Serializable

/** Command sent to [com.v2ray.ang.service.AutoModeRunService]. */
data class AutoModeMessage(
    val key: Int,
    /** Start only: test the last server again first, and stop there when it still passes. */
    val recheckFirst: Boolean = false,
    /** The user pressed connect: the service brings the tunnel up itself, with or without a screen. */
    val connect: Boolean = false,
) : Serializable

/**
 * One progress tick on the way back to the UI. The run lives in the core's own process,
 * so this crosses a broadcast rather than a flow.
 */
data class AutoModeProgressMessage(
    val running: Boolean,
    val message: String,
    val remainingMillis: Long,
    /** [com.v2ray.ang.automode.AutoModeStage] by name, for the timeline on the dashboard. */
    val stage: String = "",
    /** The run ends in a connection that is not made yet. */
    val connect: Boolean = false,
) : Serializable

/**
 * One live throughput sample from a measurement in flight.
 *
 * [baseline] separates the two things a run measures: the user's own line, and a server
 * under test. Only the second is a candidate for the "through VPN" figure.
 */
data class AutoModeSpeedMessage(
    val mbps: Double,
    val baseline: Boolean,
) : Serializable

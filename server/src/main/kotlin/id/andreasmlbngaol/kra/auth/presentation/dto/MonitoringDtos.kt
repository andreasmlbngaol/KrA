package id.andreasmlbngaol.kra.auth.presentation.dto

import kotlinx.serialization.Serializable

/** Monitoring password submission (distinct from the student password). */
@Serializable
data class MonitoringLoginRequest(
    val password: String
)

/** Monitoring token issued on a correct password; send it as the X-Monitoring-Token header. */
@Serializable
data class MonitoringLoginResponse(
    val token: String,
    val expiresInSeconds: Long
)

package id.andreasmlbngaol.kra.auth.presentation

import id.andreasmlbngaol.kra.auth.data.JwtService
import id.andreasmlbngaol.kra.auth.presentation.dto.MonitoringLoginRequest
import id.andreasmlbngaol.kra.auth.presentation.dto.MonitoringLoginResponse
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.security.MessageDigest

/**
 * Issues a monitoring token when the submitted password matches the server-side
 * `monitoring.password` configuration (the MONITORING_PASSWORD environment variable).
 * This is the researcher's gate for the monitoring/evaluation area; it is separate
 * from the student login and does not grant any student permissions.
 */
@RestController
@RequestMapping("/api/monitoring")
class MonitoringAuthController(
    private val jwtService: JwtService,
    @Value("\${monitoring.password:}") private val configuredPassword: String
) {
    @PostMapping("/login")
    fun login(@RequestBody request: MonitoringLoginRequest): ResponseEntity<Any> {
        if (configuredPassword.isBlank()) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body("Password monitoring belum dikonfigurasi di server")
        }
        val matches = MessageDigest.isEqual(
            request.password.toByteArray(Charsets.UTF_8),
            configuredPassword.toByteArray(Charsets.UTF_8)
        )
        if (!matches) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Password monitoring salah")
        }
        return ResponseEntity.ok(
            MonitoringLoginResponse(
                token = jwtService.generateMonitoringToken(),
                expiresInSeconds = jwtService.monitoringTokenExpirySeconds
            )
        )
    }
}

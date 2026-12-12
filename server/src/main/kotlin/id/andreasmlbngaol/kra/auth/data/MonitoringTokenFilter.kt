package id.andreasmlbngaol.kra.auth.data

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpMethod
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

/**
 * Second gate for monitoring/evaluation routes: even a valid student access token is not
 * enough there. Those paths additionally require a monitoring token issued only after the
 * monitoring password (from server configuration) matches. The participant-facing survey
 * submission (POST /api/evaluation/survey) is exempt and relies on the student JWT alone.
 */
@Component
class MonitoringTokenFilter(
    private val jwtService: JwtService
) : OncePerRequestFilter() {

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val path = request.requestURI
        val gated = path == "/api/dashboard" || path.startsWith("/api/dashboard/") ||
            path == "/api/evaluation" || path.startsWith("/api/evaluation/")
        val surveySubmit = request.method == HttpMethod.POST.name() && path == "/api/evaluation/survey"
        if (!gated || surveySubmit || request.method == HttpMethod.OPTIONS.name()) {
            filterChain.doFilter(request, response)
            return
        }
        val token = request.getHeader(HEADER)
        if (token != null && jwtService.verifyMonitoringToken(token)) {
            filterChain.doFilter(request, response)
            return
        }
        response.status = HttpServletResponse.SC_UNAUTHORIZED
        response.contentType = "application/json"
        response.characterEncoding = "UTF-8"
        response.writer.write("{\"error\":\"Monitoring terkunci\"}")
    }

    companion object {
        const val HEADER = "X-Monitoring-Token"
    }
}

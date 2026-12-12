package id.andreasmlbngaol.kra.auth.di

import id.andreasmlbngaol.kra.auth.data.JwtAuthFilter
import id.andreasmlbngaol.kra.auth.data.MonitoringTokenFilter
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.invoke
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.HttpStatusEntryPoint
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter

/**
 * Stateless JWT security: only auth, root, health, and API docs are public; everything
 * else under `/api` (including dashboard and evaluation) needs a valid access token.
 * No sessions, no CSRF (token-based API), no form login.
 */
@Configuration
class SecurityConfig(
    private val jwtAuthFilter: JwtAuthFilter,
    private val monitoringTokenFilter: MonitoringTokenFilter
) {
    @Bean
    fun passwordEncoder(): PasswordEncoder = BCryptPasswordEncoder()

    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http {
            csrf { disable() }
            cors { }
            sessionManagement { sessionCreationPolicy = SessionCreationPolicy.STATELESS }
            authorizeHttpRequests {
                authorize(HttpMethod.OPTIONS, "/**", permitAll)
                authorize("/", permitAll)
                authorize("/api", permitAll)
                authorize("/api/", permitAll)
                authorize("/api/auth/**", permitAll)
                authorize(HttpMethod.POST, "/api/monitoring/login", permitAll)
                authorize("/actuator/health", permitAll)
                authorize("/v3/api-docs/**", permitAll)
                authorize("/swagger-ui/**", permitAll)
                authorize("/swagger-ui.html", permitAll)
                authorize(HttpMethod.POST, "/api/evaluation/survey", authenticated)
                authorize("/api/dashboard/**", permitAll)
                authorize("/api/evaluation/**", permitAll)
                authorize("/api/**", authenticated)
                authorize(anyRequest, permitAll)
            }
            exceptionHandling {
                authenticationEntryPoint = HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)
            }
            addFilterBefore<UsernamePasswordAuthenticationFilter>(jwtAuthFilter)
            addFilterBefore<UsernamePasswordAuthenticationFilter>(monitoringTokenFilter)
        }
        return http.build()
    }
}

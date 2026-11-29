package com.construplan.config;

import java.time.Instant;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.construplan.admin.service.UsuarioDetailsService;
import com.construplan.api.dto.ApiErrorResponse;
import com.construplan.api.security.JwtAuthenticationFilter;
import com.construplan.model.entity.Rol;
import com.fasterxml.jackson.databind.ObjectMapper;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Autowired
	private UsuarioDetailsService usuarioDetailsService;

	@Autowired
	private JwtAuthenticationFilter jwtAuthenticationFilter;

	@Autowired
	private ObjectMapper objectMapper;

	// ─── Beans ────────────────────────────────────────────────────────────────

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
		return config.getAuthenticationManager();
	}

	@Bean
	public DaoAuthenticationProvider authenticationProvider() {
		DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
		provider.setUserDetailsService(usuarioDetailsService);
		provider.setPasswordEncoder(passwordEncoder());
		return provider;
	}

	@Bean
	public CorsConfigurationSource corsConfigurationSource() {
		CorsConfiguration config = new CorsConfiguration();
		config.setAllowedOriginPatterns(List.of("*"));
		config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
		config.setAllowedHeaders(List.of("Authorization", "Content-Type", "X-Device-Id"));
		config.setExposedHeaders(List.of("Authorization"));

		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/api/v1/**", config);
		return source;
	}

	// ─── Handlers Web ─────────────────────────────────────────────────────────

	@Bean
	public AuthenticationSuccessHandler successHandler() {
		return (request, response, authentication) -> {
			String authority = authentication.getAuthorities().iterator().next().getAuthority();

			String url = Rol.fromAuthority(authority).map(Rol::getDashboardUrl).orElse("/dashboard");

			response.sendRedirect(request.getContextPath() + url);
		};
	}

	@Bean
	public AuthenticationFailureHandler failureHandler() {
		return (request, response, exception) -> {
			 String mensaje;
		        if (exception.getMessage().contains("inactivo") ||
		            exception.getMessage().contains("empleado")) {
		            mensaje = "cuenta_inactiva";
		        } else {
		            mensaje = "credenciales_invalidas";
		        }

			response.sendRedirect(request.getContextPath() + "/login?error=" + mensaje);
		};
	}

	// ─── Security Filter Chain 1: API REST Móvil iOS (Stateless JWT) ──────────

	@Bean
	@Order(1)
	public SecurityFilterChain apiSecurityFilterChain(HttpSecurity http) throws Exception {
		http.securityMatcher("/api/v1/**")
				.authenticationProvider(authenticationProvider())
				.cors(Customizer.withDefaults())
				.csrf(csrf -> csrf.disable())
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(auth -> auth
						.requestMatchers("/api/v1/health", "/api/v1/auth/login").permitAll()
						.requestMatchers("/api/v1/portero/**").hasAnyAuthority(Rol.PORTERO.getAuthority(), Rol.ADMIN.getAuthority())
						.requestMatchers("/api/v1/campo/**").hasAnyAuthority(Rol.CAMPO.getAuthority(), Rol.ADMIN.getAuthority())
						.requestMatchers("/api/v1/empleado/**").hasAuthority(Rol.EMPLEADO.getAuthority())
						.anyRequest().authenticated())
				.exceptionHandling(ex -> ex
						.authenticationEntryPoint((request, response, authException) -> {
							response.setStatus(HttpStatus.UNAUTHORIZED.value());
							response.setContentType(MediaType.APPLICATION_JSON_VALUE);
							ApiErrorResponse body = ApiErrorResponse.builder()
									.timestamp(Instant.now())
									.status(HttpStatus.UNAUTHORIZED.value())
									.errorCode("UNAUTHORIZED")
									.message("Se requiere un token Bearer válido para acceder a este recurso.")
									.path(request.getRequestURI())
									.build();
							objectMapper.writeValue(response.getOutputStream(), body);
						})
						.accessDeniedHandler((request, response, accessDeniedException) -> {
							response.setStatus(HttpStatus.FORBIDDEN.value());
							response.setContentType(MediaType.APPLICATION_JSON_VALUE);
							ApiErrorResponse body = ApiErrorResponse.builder()
									.timestamp(Instant.now())
									.status(HttpStatus.FORBIDDEN.value())
									.errorCode("FORBIDDEN")
									.message("Tu rol no tiene permisos para ejecutar esta acción.")
									.path(request.getRequestURI())
									.build();
							objectMapper.writeValue(response.getOutputStream(), body);
						}))
				.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}

	// ─── Security Filter Chain 2: Aplicación Web Thymeleaf (Sesión + CSRF) ───

	@Bean
	@Order(2)
	public SecurityFilterChain webSecurityFilterChain(HttpSecurity http) throws Exception {
		http.authenticationProvider(authenticationProvider())

				.authorizeHttpRequests(auth -> auth
						// Recursos públicos
						.requestMatchers("/login", "/css/**", "/js/**", "/img/**", "/webjars/**").permitAll()
						// Rutas por rol — usa el authority del enum
						.requestMatchers("/admin/**").hasAuthority(Rol.ADMIN.getAuthority())
						.requestMatchers("/oficina/**").hasAuthority(Rol.OFICINA.getAuthority())
						.requestMatchers("/campo/**").hasAuthority(Rol.CAMPO.getAuthority())
						.requestMatchers("/empleado/**").hasAuthority(Rol.EMPLEADO.getAuthority())
						.requestMatchers("/portero/**").hasAnyAuthority(Rol.PORTERO.getAuthority(), Rol.ADMIN.getAuthority())
						// Cualquier otra ruta requiere autenticación
						.anyRequest().authenticated())

				.formLogin(form -> form.loginPage("/login").loginProcessingUrl("/login")
						.successHandler(successHandler()).failureHandler(failureHandler()).permitAll())

				.logout(logout -> logout.logoutUrl("/logout").logoutSuccessUrl("/login?mensaje=sesion_cerrada")
						.invalidateHttpSession(true).deleteCookies("JSESSIONID").permitAll())

				.sessionManagement(session -> session.maximumSessions(1) // Un solo login por usuario
						.expiredUrl("/login?mensaje=sesion_expirada") // Si la sesión expira
				);

		return http.build();
	}
}

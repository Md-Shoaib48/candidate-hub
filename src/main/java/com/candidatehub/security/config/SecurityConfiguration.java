package com.candidatehub.security.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

@Configuration
public class SecurityConfiguration {

	private static final String[] ALLOWED_API_WHITELIST = { "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html",
			"/swagger-resources/**", "/actuator/health", "/actuator/info" };

	private final JwtAuthenticationFilter jwtAuthenticationFilter;
	private final HandlerExceptionResolver handlerExceptionResolver;

	public SecurityConfiguration(JwtAuthenticationFilter jwtAuthenticationFilter,
			@Qualifier("handlerExceptionResolver") HandlerExceptionResolver handlerExceptionResolver) {
		this.jwtAuthenticationFilter = jwtAuthenticationFilter;
		this.handlerExceptionResolver = handlerExceptionResolver;
	}

	@Bean
	SecurityFilterChain build(HttpSecurity httpSecurity) throws Exception {

		return httpSecurity.csrf(CsrfConfigurer::disable)
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.exceptionHandling(e -> e
						.authenticationEntryPoint(
								(req, res, ex) -> handlerExceptionResolver.resolveException(req, res, null, ex))
						.accessDeniedHandler(
								(req, res, ex) -> handlerExceptionResolver.resolveException(req, res, null, ex)))
				.authorizeHttpRequests(req -> req.requestMatchers("/auth/v1/**").permitAll()
						.requestMatchers("/**").permitAll())
//						.requestMatchers(ALLOWED_API_WHITELIST).permitAll().anyRequest().authenticated())
				.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class).build();

	}

	@Bean
	AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration)
			throws Exception {
		return authenticationConfiguration.getAuthenticationManager();
	}

	@Bean
	PasswordEncoder passwordEncoder() {

		return new BCryptPasswordEncoder();
	}

}

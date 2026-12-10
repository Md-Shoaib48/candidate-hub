package com.candidatehub.security.config;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.candidatehub.constants.AppConstants;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	private static final Logger LOGGER = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

	private JwtUtils jwtUtils;
	private UserDetailsService userDetailsService;

	public JwtAuthenticationFilter(JwtUtils jwtUtils, UserDetailsService userDetailsService) {
		this.jwtUtils = jwtUtils;
		this.userDetailsService = userDetailsService;
	}

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		return request.getServletPath().startsWith("/auth/v1/");
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		final String authHeader = request.getHeader(AppConstants.AUTH_HEADER);

		if (authHeader != null && authHeader.startsWith(AppConstants.AUTH_PREFIX)
				&& SecurityContextHolder.getContext().getAuthentication() == null) {

			String token = authHeader.substring(AppConstants.AUTH_PREFIX.length()).trim();

			try {
				String username = jwtUtils.extractUsername(token);

				if (username != null && !username.isBlank()) {
					UserDetails user = userDetailsService.loadUserByUsername(username);

					if (jwtUtils.validateToken(token, user)) {
						UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(user, null,
								user.getAuthorities());
						auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
						SecurityContextHolder.getContext().setAuthentication(auth);
					}
				}
			} catch (JwtException | IllegalArgumentException | UsernameNotFoundException e) {

				LOGGER.warn("JWT authentication failed: {}", e.getClass().getSimpleName());
				SecurityContextHolder.clearContext();
			}
		}

		filterChain.doFilter(request, response);
	}

}

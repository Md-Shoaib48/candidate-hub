package com.candidatehub.security.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.candidatehub.candidate.dto.Response;
import com.candidatehub.constants.AppConstants;
import com.candidatehub.security.config.JwtUtils;
import com.candidatehub.security.dto.AuthResponse;
import com.candidatehub.security.dto.LoginRequest;
import com.candidatehub.security.dto.UserRequest;
import com.candidatehub.security.entity.UserEntity;
import com.candidatehub.security.exception.UserAlreadyExistsException;
import com.candidatehub.security.repo.UserRepository;
import com.candidatehub.security.service.AuthService;
import com.candidatehub.util.UtilityClass;

@Service
public class AuthServiceImpl implements AuthService {

	private static final Logger LOGGER = LoggerFactory.getLogger(AuthServiceImpl.class);

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final AuthenticationManager authenticationManager;
	private final JwtUtils jwtUtils;

	public AuthServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder,
			AuthenticationManager authenticationManager, JwtUtils jwtUtils) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.authenticationManager = authenticationManager;
		this.jwtUtils = jwtUtils;
	}

	@Override
	@Transactional
	public Response register(UserRequest userRequest) {

		String username = UtilityClass.normalize(userRequest.getUsername());
		String password = userRequest.getPassword().trim();

		if (userRepository.existsByUsername(username)) {
			throw new UserAlreadyExistsException("User already registered with given email.");
		}

		UserEntity user = UserEntity.builder().password(passwordEncoder.encode(password)).username(username)
				.role(userRequest.getRole()).build();

		try {
			userRepository.save(user);
			LOGGER.info("User registered :: id: {} role: {}", user.getId(), user.getRole());
		} catch (DataIntegrityViolationException e) {
			LOGGER.warn("User already registered!");
			throw new UserAlreadyExistsException("User already registered with given email.");
		}

		return Response.builder().status(AppConstants.SUCCESS).message("User registered successfully!").build();
	}

	@Override
	public Response handleSignin(LoginRequest loginRequest) {

		String username = UtilityClass.normalize(loginRequest.getUsername());
		String password = loginRequest.getPassword().trim();

		Authentication authentication = authenticationManager
				.authenticate(new UsernamePasswordAuthenticationToken(username, password));

		UserDetails userDetails = (UserDetails) authentication.getPrincipal();
		String token = jwtUtils.generateToken(userDetails);

		LOGGER.info("User authenticated :: role: {}", userDetails.getAuthorities());

		return Response.builder().status(AppConstants.SUCCESS).message("Login successful!")
				.data(AuthResponse.builder().token(token).tokenType("Bearer").build()).build();
	}

}

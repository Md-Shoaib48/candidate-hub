package com.candidatehub.security.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.candidatehub.candidate.dto.Response;
import com.candidatehub.security.dto.LoginRequest;
import com.candidatehub.security.dto.UserRequest;
import com.candidatehub.security.service.AuthService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth/v1")
public class AuthController {

	private static final Logger LOGGER = LoggerFactory.getLogger(AuthController.class);

	private AuthService authService;

	public AuthController(AuthService authService) {
		super();
		this.authService = authService;
	}

	@PostMapping(value = "/register")
	public ResponseEntity<Response> registerUser(@Valid @RequestBody UserRequest userRequest) {

		Response response = authService.register(userRequest);
		LOGGER.info("User registration success!");
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@PostMapping(value = "/signin")
	public ResponseEntity<Response> handleSignin(@Valid @RequestBody LoginRequest loginRequest) {

		return ResponseEntity.ok(authService.handleSignin(loginRequest));
	}

}

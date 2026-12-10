package com.candidatehub.security.service;

import com.candidatehub.candidate.dto.Response;
import com.candidatehub.security.dto.LoginRequest;
import com.candidatehub.security.dto.UserRequest;

public interface AuthService {

	Response register(UserRequest userRequest);

	Response handleSignin(LoginRequest loginRequest);

}

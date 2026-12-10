package com.candidatehub.security.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginRequest {

	@NotBlank(message = "Username/Email is required")
	@Email(message = "Email must be a valid email address")
	private String username;

	@NotBlank(message = "Password is required")
	private String password;

}
